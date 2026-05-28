package com.cliniqo.whatsapp.controller;

import com.cliniqo.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/webhooks/whatsapp")
public class WhatsAppWebhookController {
    private final String verifyToken;
    public WhatsAppWebhookController(@Value("${whatsapp.verify-token}") String verifyToken) { this.verifyToken = verifyToken; }
    @Operation(summary = "Verify WhatsApp webhook")
    @GetMapping
    public ResponseEntity<String> verify(@RequestParam("hub.mode") String mode, @RequestParam("hub.verify_token") String token, @RequestParam("hub.challenge") String challenge) {
        if ("subscribe".equals(mode) && verifyToken.equals(token)) return ResponseEntity.ok(challenge);
        return ResponseEntity.status(403).body("Forbidden");
    }
    @Operation(summary = "Receive WhatsApp webhook")
    @PostMapping
    public ApiResponse<Void> receive(@RequestBody String payload) {
        return ApiResponse.success(null, "Webhook received");
    }
}
