package service;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class OtpServiceTest {

    OtpService otpService;

    @BeforeEach
    void setup() {
        otpService = new OtpService();
    }

    // ✅ OTP Generation
    @Test
    void otpGenerationTest() {
        String otp = otpService.generateOTP("alex@mail.com");
        assertNotNull(otp);
        assertEquals(6, otp.length());
    }

    // ✅ OTP Verification Success
    @Test
    void otpVerificationSuccessTest() {
        String otp = otpService.generateOTP("alex@mail.com");
        assertTrue(otpService.verifyOTP("alex@mail.com", otp));
    }

    // ✅ OTP Verification Failure
    @Test
    void otpVerificationFailTest() {
        otpService.generateOTP("alex@mail.com");
        assertFalse(otpService.verifyOTP("alex@mail.com", "000000"));
    }
}