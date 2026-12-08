
package week_05;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import org.bouncycastle.asn1.ASN1ObjectIdentifier;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x500.X500NameBuilder;
import org.bouncycastle.asn1.x500.style.BCStyle;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

/**
 * Bài 5.4 - Tạo chứng chỉ X.509 tự ký.
 * RSA 2048 bit, SHA256withRSA, thời hạn 365 ngày.
 */
public final class SSLUtil {

    private SSLUtil() {
    }

    public static X509Certificate generate(
            String cn, String o, String ou,
            String l, String st, String c) throws Exception {

        if (cn == null || cn.isBlank()) {
            throw new IllegalArgumentException(
                    "CN (Common Name) không được để trống.");
        }

        if (c != null && !c.isBlank()
                && !c.trim().matches("[A-Za-z]{2}")) {
            throw new IllegalArgumentException(
                    "C (Country) phải là mã 2 chữ cái, ví dụ VN.");
        }

        // 1. Tạo cặp khóa RSA 2048 bit
        KeyPairGenerator gen =
                KeyPairGenerator.getInstance("RSA");

        gen.initialize(2048);

        KeyPair kp = gen.generateKeyPair();

        // 2. Tạo tên chủ thể X.509
        X500NameBuilder dn =
                new X500NameBuilder(BCStyle.INSTANCE);

        dn.addRDN(BCStyle.CN, cn.trim());

        add(dn, BCStyle.O, o);
        add(dn, BCStyle.OU, ou);
        add(dn, BCStyle.L, l);
        add(dn, BCStyle.ST, st);
        add(dn, BCStyle.C, c);

        X500Name name = dn.build();

        Instant now = Instant.now();

        BigInteger serial = new BigInteger(
                64, new SecureRandom()).setBit(63);

        // 3. Xây dựng chứng chỉ tự ký
        JcaX509v3CertificateBuilder builder =
                new JcaX509v3CertificateBuilder(
                        name,
                        serial,
                        Date.from(now.minusSeconds(60)),
                        Date.from(now.plusSeconds(365L * 24 * 3600)),
                        name,
                        kp.getPublic()
                );

        // 4. Ký chứng chỉ bằng SHA256withRSA
        X509Certificate cert =
                new JcaX509CertificateConverter()
                        .getCertificate(
                                builder.build(
                                        new JcaContentSignerBuilder(
                                                "SHA256withRSA")
                                                .build(kp.getPrivate())
                                )
                        );

        // 5. Kiểm tra chữ ký bằng khóa công khai
        cert.verify(kp.getPublic());

        return cert;
    }

    /** Thêm thuộc tính vào tên chủ thể nếu có dữ liệu. */
    private static void add(
            X500NameBuilder builder,
            ASN1ObjectIdentifier oid,
            String value) {

        if (value != null && !value.isBlank()) {
            builder.addRDN(oid, value.trim());
        }
    }

    /** Chuyển chứng chỉ sang định dạng PEM. */
    public static String toPem(X509Certificate cert)
            throws Exception {

        String b64 = Base64.getMimeEncoder(
                64, "\n".getBytes(StandardCharsets.US_ASCII))
                .encodeToString(cert.getEncoded());

        return "-----BEGIN CERTIFICATE-----\n"
                + b64
                + "\n-----END CERTIFICATE-----\n";
    }

    /** Tính dấu vân tay SHA-256 của chứng chỉ. */
    public static String fingerprint(X509Certificate cert)
            throws Exception {

        return HashUtil.toHex(
                MessageDigest.getInstance("SHA-256")
                        .digest(cert.getEncoded()));
    }

    /** Lấy thông tin tóm tắt của chứng chỉ. */
    public static String describe(X509Certificate cert)
            throws Exception {

        return "Subject : "
                + cert.getSubjectX500Principal().getName()
                + "\n"
                + "Issuer : "
                + cert.getIssuerX500Principal().getName()
                + "\n"
                + "Serial : "
                + cert.getSerialNumber().toString(16).toUpperCase()
                + "\n"
                + "Valid : "
                + cert.getNotBefore()
                + " -> "
                + cert.getNotAfter()
                + "\n"
                + "Algorithm : "
                + cert.getSigAlgName()
                + ", khóa "
                + cert.getPublicKey().getAlgorithm()
                + " 2048 bit\n"
                + "SHA-256 fingerprint: "
                + fingerprint(cert);
    }
}
