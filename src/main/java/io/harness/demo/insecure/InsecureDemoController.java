package io.harness.demo.insecure;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Random;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * DEMO ONLY. This controller is intentionally insecure so that SAST scanners such as Semgrep have
 * findings to report. It exists only on the {@code demo/insecure-code} branch and is registered only
 * when the {@code demo-insecure} Spring profile is active, which no default build, test, image or
 * deployment enables. Never activate this profile outside a disposable demo environment.
 */
@Profile("demo-insecure")
@RestController
@RequestMapping("/insecure")
public class InsecureDemoController {

  private static final String DATA_DIR = "/var/demo/";

  // Hard-coded credential (CWE-798). Fake value, demo only.
  private static final String ADMIN_PASSWORD = "Adm1n-Demo-0nly-9fK2xQ";

  /** Weak hash algorithm (CWE-327). */
  @GetMapping("/hash")
  public String hash(@RequestParam String value) throws NoSuchAlgorithmException {
    MessageDigest digest = MessageDigest.getInstance("MD5");
    return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
  }

  /** OS command injection through unsanitised request input (CWE-78). */
  @GetMapping("/ping")
  public String ping(@RequestParam String host) throws IOException {
    Process process = Runtime.getRuntime().exec("ping -c 1 " + host);
    return new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
  }

  /** Path traversal through unsanitised request input (CWE-22). */
  @GetMapping("/file")
  public String file(@RequestParam String name) throws IOException {
    return Files.readString(Path.of(DATA_DIR + name));
  }

  /** Predictable token from a non-cryptographic random source (CWE-330). */
  @GetMapping("/token")
  public String token() {
    return Long.toHexString(new Random().nextLong());
  }

  /** Compares against a hard-coded password. */
  @GetMapping("/admin")
  public String admin(@RequestParam String password) {
    return ADMIN_PASSWORD.equals(password) ? "welcome" : "denied";
  }
}
