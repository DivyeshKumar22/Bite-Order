package foodapp.foodapp.controllers.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import foodapp.foodapp.EmailSenderService;
import foodapp.foodapp.Response;

import foodapp.foodapp.entity.VerifyUser;
import foodapp.foodapp.repository.VerifyUserRepository;
import jakarta.transaction.Transactional;

@RestController
@RequestMapping("/api")
public class ForgotPassword {

  @Autowired
  private VerifyUserRepository verifyUserRepository;

  @Autowired
  private EmailSenderService emailSenderService;

  @GetMapping("/send-otp")
public Response sendOtp(@RequestParam String email) {
    // Generate OTP
    String OTP = (int) Math.floor(100000 + Math.random() * 9000000) + "";

    // Create HTML content for the email body
    String htmlContent = "<html>"
            + "<head>"
            + "<style>"
            + "body { font-family: Arial, sans-serif; background-color: #f0f8ff; padding: 20px; margin: 0; }"
            + ".email-container { max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 12px; padding: 20px; box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1); }"
            + ".header { color: #4CAF50; text-align: center; font-size: 28px; font-weight: bold; margin-bottom: 20px; }"
            + ".otp-box { background-color: #e2f9e1; padding: 20px; text-align: center; font-size: 36px; color: #2d6a4f; font-weight: bold; border-radius: 8px; transition: transform 0.3s ease; }"
            + ".otp-box:hover { transform: scale(1.1); cursor: pointer; }"
            + ".instructions { font-size: 16px; color: #333; text-align: center; margin-top: 15px; }"
            + ".footer { font-size: 14px; color: #777; text-align: center; margin-top: 20px; }"
            + ".warning { font-size: 14px; color: #ff6347; text-align: center; margin-top: 10px; font-weight: bold; }"
            + "</style>"
            + "</head>"
            + "<body>"
            + "<div class='email-container'>"
            + "<div class='header'>Feastly - OTP Verification</div>"
            + "<div class='instructions'>Hello,</div>"
            + "<div class='instructions'>Your OTP for Feastly is:</div>"
            + "<div class='otp-box'>" + OTP + "</div>"
            + "<div class='instructions'>Please enter this OTP in the application to complete your verification.</div>"
            + "<div class='footer'>This OTP is valid for 10 minutes. Do not share it with anyone.</div>"
            + "<div class='warning'>Warning: Do not share your OTP with anyone. If you did not request this, please ignore this email.</div>"
            + "</div>"
            + "</body>"
            + "</html>";

    // Send email using the EmailSenderService
    emailSenderService.sendEmail(
            email,
            "Feastly-(Forgot Password)",
            htmlContent);

    // Save OTP and email in the database
    VerifyUser verifyUser = new VerifyUser();
    verifyUser.setEmail(email);
    verifyUser.setOtp(OTP);
    verifyUserRepository.save(verifyUser);

    // Response message
    Response response = new Response();
    response.message = "OTP Sent Successfully";
    response.status = 200;
    return response;
}


  // /api/verify-otp?email=r.rahul.developer@gmail.com&otp=123456
  @GetMapping("/verify-otp")
  @Transactional
  public Response verifyOtp(
      @RequestParam String email,
      @RequestParam String otp) {
    VerifyUser verifyUser = verifyUserRepository.findByEmail(email);
    if (verifyUser.getOtp().equals(otp)) {
      verifyUserRepository.deleteByEmail(email);
      Response response = new Response();
      response.message = "OTP Verified Successfully";
      response.status = 200;
      return response;
    }
    Response response = new Response();
    response.message = "OTP Verification Failed";
    response.status = 400;
    return response;
  }
}