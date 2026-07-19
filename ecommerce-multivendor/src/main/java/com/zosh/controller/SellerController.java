// package com.zosh.controller;
// import com.zosh.config.JwtProvider;
// import com.zosh.domain.AccountStatus;
// import com.zosh.domain.USER_ROLE;
// import com.zosh.exception.SellerException;
// import com.zosh.model.Seller;
// import com.zosh.model.SellerReport;
// import com.zosh.model.VerificationCode;
// import com.zosh.repository.VerificationCodeRepository;
// import com.zosh.response.ApiResponse;
// import com.zosh.response.AuthResponse;
// import com.zosh.service.*;
// import com.zosh.service.impl.CustomeUserServiceImplementation;
// import com.zosh.utils.OtpUtils;
// import jakarta.mail.MessagingException;
// import lombok.RequiredArgsConstructor;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.authentication.BadCredentialsException;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.security.core.Authentication;
// import org.springframework.security.core.GrantedAuthority;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.security.core.userdetails.UserDetails;
// import org.springframework.web.bind.annotation.*;
// import java.util.Collection;
// import java.util.List;
// @RestController
// @RequestMapping("/sellers")
// @RequiredArgsConstructor
// public class SellerController {
//     private final SellerService sellerService;
//     private final SellerReportService sellerReportService;
//     private final EmailService emailService;
//     private final VerificationCodeRepository verificationCodeRepository;
//     private final VerificationService verificationService;
//     private final JwtProvider jwtProvider;
//     private final CustomeUserServiceImplementation customeUserServiceImplementation;
//     @PostMapping("/sent/login-top")
//     public ResponseEntity<ApiResponse> sentLoginOtp(@RequestBody VerificationCode req) throws MessagingException, SellerException {
//         Seller seller = sellerService.getSellerByEmail(req.getEmail());
//         String otp = OtpUtils.generateOTP();
//         VerificationCode verificationCode = verificationService.createVerificationCode(otp, req.getEmail());
//         String subject = "Annadata Market Login Otp";
//         String text = "your login otp is - ";
//         emailService.sendVerificationOtpEmail(req.getEmail(), verificationCode.getOtp(), subject, text);
//         ApiResponse res = new ApiResponse();
//         res.setMessage("otp sent");
//         return new ResponseEntity<>(res, HttpStatus.CREATED);
//     }
//     @PostMapping("/verify/login-top")
//     public ResponseEntity<AuthResponse> verifyLoginOtp(@RequestBody VerificationCode req) throws MessagingException, SellerException {
// //        Seller savedSeller = sellerService.createSeller(seller);
//         String otp = req.getOtp();
//         String email = req.getEmail();
//         VerificationCode verificationCode = verificationCodeRepository.findByEmail(email);
//         if (verificationCode == null || !verificationCode.getOtp().equals(otp)) {
//             throw new SellerException("wrong otp...");
//         }
//         Authentication authentication = authenticate(req.getEmail());
//         SecurityContextHolder.getContext().setAuthentication(authentication);
//         String token = jwtProvider.generateToken(authentication);
//         AuthResponse authResponse = new AuthResponse();
//         authResponse.setMessage("Login Success");
//         authResponse.setJwt(token);
//         Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
//         String roleName = authorities.isEmpty() ? null : authorities.iterator().next().getAuthority();
//         authResponse.setRole(USER_ROLE.valueOf(roleName));
//         return new ResponseEntity<AuthResponse>(authResponse, HttpStatus.OK);
//     }
//     private Authentication authenticate(String username) {
//         UserDetails userDetails = customeUserServiceImplementation.loadUserByUsername("seller_" + username);
//         System.out.println("sign in userDetails - " + userDetails);
//         if (userDetails == null) {
//             System.out.println("sign in userDetails - null " + userDetails);
//             throw new BadCredentialsException("Invalid username or password");
//         }
//         return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
//     }
//     @PatchMapping("/verify/{otp}")
//     public ResponseEntity<Seller> verifySellerEmail(@PathVariable String otp) throws SellerException {
//         VerificationCode verificationCode = verificationCodeRepository.findByOtp(otp);
//         if (verificationCode == null || !verificationCode.getOtp().equals(otp)) {
//             throw new SellerException("wrong otp...");
//         }
//         Seller seller = sellerService.verifyEmail(verificationCode.getEmail(), otp);
//         return new ResponseEntity<>(seller, HttpStatus.OK);
//     }
//     @PostMapping
//     public ResponseEntity<Seller> createSeller(@RequestBody Seller seller) throws SellerException, MessagingException {
//         Seller savedSeller = sellerService.createSeller(seller);
//         String otp = OtpUtils.generateOTP();
//         VerificationCode verificationCode = verificationService.createVerificationCode(otp, seller.getEmail());
//         String subject = "Annadata Market Email Verification Code";
//         String text = "Welcome to Annadata Market, verify your account using this link ";
//         String frontend_url = "http://localhost:3000/verify-seller/";
//         emailService.sendVerificationOtpEmail(seller.getEmail(), verificationCode.getOtp(), subject, text + frontend_url);
//         return new ResponseEntity<>(savedSeller, HttpStatus.CREATED);
//     }
//     @GetMapping("/{id}")
//     public ResponseEntity<Seller> getSellerById(@PathVariable Long id) throws SellerException {
//         Seller seller = sellerService.getSellerById(id);
//         return new ResponseEntity<>(seller, HttpStatus.OK);
//     }
//     @GetMapping("/profile")
//     public ResponseEntity<Seller> getSellerByJwt(
//             @RequestHeader("Authorization") String jwt) throws SellerException {
//         String email = jwtProvider.getEmailFromJwtToken(jwt);
//         Seller seller = sellerService.getSellerByEmail(email);
//         return new ResponseEntity<>(seller, HttpStatus.OK);
//     }
//     @GetMapping("/report")
//     public ResponseEntity<SellerReport> getSellerReport(
//             @RequestHeader("Authorization") String jwt) throws SellerException {
//         String email = jwtProvider.getEmailFromJwtToken(jwt);
//         Seller seller = sellerService.getSellerByEmail(email);
//         SellerReport report = sellerReportService.getSellerReport(seller);
//         return new ResponseEntity<>(report, HttpStatus.OK);
//     }
//     @GetMapping
//     public ResponseEntity<List<Seller>> getAllSellers(
//             @RequestParam(required = false) AccountStatus status) {
//         List<Seller> sellers = sellerService.getAllSellers(status);
//         return ResponseEntity.ok(sellers);
//     }
//     @PatchMapping()
//     public ResponseEntity<Seller> updateSeller(
//             @RequestHeader("Authorization") String jwt, @RequestBody Seller seller) throws SellerException {
//         Seller profile = sellerService.getSellerProfile(jwt);
//         Seller updatedSeller = sellerService.updateSeller(profile.getId(), seller);
//         return ResponseEntity.ok(updatedSeller);
//     }
//     @DeleteMapping("/{id}")
//     public ResponseEntity<Void> deleteSeller(@PathVariable Long id) throws SellerException {
//         sellerService.deleteSeller(id);
//         return ResponseEntity.noContent().build();
//     }
// }
package com.zosh.controller;

import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.zosh.config.JwtProvider;
import com.zosh.domain.AccountStatus;
import com.zosh.domain.USER_ROLE;
import com.zosh.exception.SellerException;
import com.zosh.model.CommissionSetting;
import com.zosh.model.Order;
import com.zosh.model.Seller;
import com.zosh.model.SellerReport;
import com.zosh.model.VerificationCode;
import com.zosh.repository.CommissionSettingRepository;
import com.zosh.repository.OrderRepository;
import com.zosh.repository.VerificationCodeRepository;
import com.zosh.response.ApiResponse;
import com.zosh.response.AuthResponse;
import com.zosh.response.CommissionSummaryResponse;
import com.zosh.service.EmailService;
import com.zosh.service.SellerReportService;
import com.zosh.service.SellerService;
import com.zosh.service.VerificationService;
import com.zosh.service.impl.CustomeUserServiceImplementation;
import com.zosh.utils.OtpUtils;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// ✅ FIX B7: /sellers URL structure rakha — AppConfig mein public rules add kiye
//            Public endpoints: POST /sellers, GET /sellers/{id}, login OTP endpoints
//            Protected endpoints: GET /sellers/profile, GET /sellers/report (authenticated)
// ✅ FIX B13: @Autowired HATAYA — sirf @RequiredArgsConstructor (constructor injection) use ho
@Slf4j
@RestController
@RequestMapping("/sellers")
@RequiredArgsConstructor // ✅ @Autowired nahi — consistent constructor injection
public class SellerController {

    private final SellerService sellerService;
    private final SellerReportService sellerReportService;
    private final EmailService emailService;
    private final VerificationCodeRepository verificationCodeRepository;
    private final VerificationService verificationService;
    private final JwtProvider jwtProvider;
    private final CustomeUserServiceImplementation customeUserServiceImplementation;

    private final CommissionSettingRepository commissionRepo;
    private final OrderRepository orderRepository;

    @Value("${frontend.url:http://localhost:5173}")
    private String frontendUrl;

    // ─── Public: OTP bhejo ───────────────────────────────────────
    @PostMapping("/sent/login-top")
    public ResponseEntity<ApiResponse> sentLoginOtp(
            @RequestBody VerificationCode req) throws MessagingException, SellerException {

        Seller seller = sellerService.getSellerByEmail(req.getEmail());
        String otp = OtpUtils.generateOTP();
        verificationService.createVerificationCode(otp, req.getEmail());

        emailService.sendVerificationOtpEmail(
                req.getEmail(), otp,
                "Annadata Market — Login OTP",
                "Aapka login OTP hai: "
        );

        ApiResponse res = new ApiResponse();
        res.setMessage("OTP sent successfully");
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    // ─── Public: OTP verify karke login ─────────────────────────
    @PostMapping("/verify/login-top")
    public ResponseEntity<AuthResponse> verifyLoginOtp(
            @RequestBody VerificationCode req) throws SellerException {



        String otp = req.getOtp();
        String email = req.getEmail();

         VerificationCode verificationCode = verificationCodeRepository.findByEmail(email);

        System.out.println("EMAIL FROM REQUEST = " + req.getEmail());
    System.out.println("OTP FROM REQUEST = " + req.getOtp());

//     VerificationCode verificationCode =
//             verificationCodeRepository.findByEmail(req.getEmail());

    System.out.println("OTP FROM DB = "
            + (verificationCode != null ? verificationCode.getOtp() : "NULL"));



       
        if (verificationCode == null || !verificationCode.getOtp().equals(otp)) {
            throw new SellerException("Invalid OTP");
        }

        Authentication authentication = authenticateSeller(email);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = jwtProvider.generateToken(authentication);

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        String roleName = authorities.isEmpty() ? null
                : authorities.iterator().next().getAuthority();

        AuthResponse authResponse = new AuthResponse();
        authResponse.setMessage("Login successful");
        authResponse.setJwt(token);
        authResponse.setRole(USER_ROLE.valueOf(roleName));

        log.info("Seller logged in: {}", email);
        return new ResponseEntity<>(authResponse, HttpStatus.OK);
    }

    // ─── Public: Email verify karo OTP se ───────────────────────
    @PatchMapping("/verify/{otp}")
    public ResponseEntity<Seller> verifySellerEmail(
            @PathVariable String otp) throws SellerException {

        VerificationCode verificationCode = verificationCodeRepository.findByOtp(otp);
        if (verificationCode == null || !verificationCode.getOtp().equals(otp)) {
            throw new SellerException("Invalid OTP");
        }

        Seller seller = sellerService.verifyEmail(verificationCode.getEmail(), otp);
        return new ResponseEntity<>(seller, HttpStatus.OK);
    }

    // ─── Public: Seller register ─────────────────────────────────
    @PostMapping
    public ResponseEntity<Seller> createSeller(
            @RequestBody Seller seller) throws SellerException, MessagingException {

        Seller savedSeller = sellerService.createSeller(seller);

        String otp = OtpUtils.generateOTP();
        verificationService.createVerificationCode(otp, seller.getEmail());

        String verificationLink = frontendUrl + "/verify-seller/" + otp;
        emailService.sendVerificationOtpEmail(
                seller.getEmail(), otp,
                "Annadata Market — Email Verification",
                "Welcome! Apna account verify karein: " + verificationLink
        );

        log.info("New seller registered: {}", seller.getEmail());
        return new ResponseEntity<>(savedSeller, HttpStatus.CREATED);
    }

    // ─── Public: Seller by ID ────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<Seller> getSellerById(
            @PathVariable Long id) throws SellerException {

        Seller seller = sellerService.getSellerById(id);
        return new ResponseEntity<>(seller, HttpStatus.OK);
    }

    // ─── Protected: Seller ka apna profile ──────────────────────
    @GetMapping("/profile")
    public ResponseEntity<Seller> getSellerByJwt(
            @RequestHeader("Authorization") String jwt) throws SellerException {

        String email = jwtProvider.getEmailFromJwtToken(jwt);
        Seller seller = sellerService.getSellerByEmail(email);
        return new ResponseEntity<>(seller, HttpStatus.OK);
    }

    // ─── Protected: Seller report ────────────────────────────────
    @GetMapping("/report")
    public ResponseEntity<SellerReport> getSellerReport(
            @RequestHeader("Authorization") String jwt) throws SellerException {

        String email = jwtProvider.getEmailFromJwtToken(jwt);
        Seller seller = sellerService.getSellerByEmail(email);
        SellerReport report = sellerReportService.getSellerReport(seller);
        return new ResponseEntity<>(report, HttpStatus.OK);
    }

    // ─── Admin: Saare sellers ────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Seller>> getAllSellers(
            @RequestParam(required = false) AccountStatus status) {

        List<Seller> sellers = sellerService.getAllSellers(status);
        return ResponseEntity.ok(sellers);
    }

    // ─── Protected: Seller profile update ───────────────────────
    @PatchMapping
    public ResponseEntity<Seller> updateSeller(
            @RequestHeader("Authorization") String jwt,
            @RequestBody Seller seller) throws SellerException {

        Seller profile = sellerService.getSellerProfile(jwt);
        Seller updatedSeller = sellerService.updateSeller(profile.getId(), seller);
        return ResponseEntity.ok(updatedSeller);
    }

    // ─── Admin: Seller delete ────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSeller(
            @PathVariable Long id) throws SellerException {

        sellerService.deleteSeller(id);
        return ResponseEntity.noContent().build();
    }

    // ─── Private helper ──────────────────────────────────────────
    private Authentication authenticateSeller(String email) {
        // seller_ prefix se seller ka UserDetails load hota hai
        UserDetails userDetails = customeUserServiceImplementation
                .loadUserByUsername("seller_" + email);

        if (userDetails == null) {
            throw new BadCredentialsException("Seller not found: " + email);
        }
        return new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
    }


    @GetMapping("/commission-preview/{orderId}")
public CommissionSummaryResponse previewCommission(
        @PathVariable Long orderId
) {

    Order order =
            orderRepository.findById(orderId).orElseThrow();

    CommissionSetting setting =
            commissionRepo.findTopByOrderByCreatedAtDesc()
                    .orElseThrow();

    double orderAmount =
            order.getTotalSellingPrice();

    double commission =
            orderAmount *
            setting.getPlatformCommissionPercent() / 100;

    double delivery =
            setting.getDeliveryCharge();

    double farmerReceives =
            orderAmount -
            commission -
            delivery;

    CommissionSummaryResponse response =
            new CommissionSummaryResponse();

    response.setOrderAmount(orderAmount);

    response.setCommissionPercent(
            setting.getPlatformCommissionPercent()
    );

    response.setCommissionAmount(
            commission
    );

    response.setDeliveryCharge(
            delivery
    );

    response.setFarmerReceives(
            farmerReceives
    );

    return response;
}
}
