package cn.tfb.msshop.ttlibrary.util;

import java.net.URLDecoder;
import java.net.URLEncoder;

import cn.tfb.msshop.ttlibrary.net.encryanddecry.Base64Utils;
import cn.tfb.msshop.ttlibrary.net.encryanddecry.RSAUtils;


/**
 * 加解密
 */

public class CipherUtils {

    public static String Encrypt(String sSrc) throws Exception {
        System.out.println("加密前：" + sSrc);
        byte[] encodedData = RSAUtils.encryptByPublicKey(sSrc.getBytes(), "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDJ69LASbfou/o+QhVNi5gxoeZ5m+8rDxrwgTwRxXArB7LUNisVMe3Iruxc3NKVECZ+uCJxGg+oNx5XvlS0oCXyZx1ZdAJoNoLxB0G9d4rhLbhpNoKgV3yKS4/SkgW/Mwp5LTytRAz1iK+MnU6lgIeQlasNK9iBdQ/YbHI1WNCF1QIDAQAB");
        String str = Base64Utils.encode(encodedData);
        str = URLEncoder.encode(str, "utf-8");
        System.out.println("加密后：" + str);
        return str;
    }

    public static String Decrypt(String sSrc) throws Exception {
        try {
            String str = URLDecoder.decode(sSrc, "utf-8");
            System.out.println("response：" + sSrc);
            byte[] decodedData = RSAUtils.decryptByPrivateKey(Base64Utils.decode(str), "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBAMnr0sBJt+i7+j5CFU2LmDGh5nmb7ysPGvCBPBHFcCsHstQ2KxUx7ciu7Fzc0pUQJn64InEaD6g3Hle+VLSgJfJnHVl0Amg2gvEHQb13iuEtuGk2gqBXfIpLj9KSBb8zCnktPK1EDPWIr4ydTqWAh5CVqw0r2IF1D9hscjVY0IXVAgMBAAECgYAw8fb+IWBxC8/W85HSYDoeHc6OP9wzpc+z6L+01xUfeRhCFHdRBe9LrAsjX2u0MlwCb4P5woV1ExdJ0ZsaxY8sysc89Ga2m2d86zAhimgXTYffGlFHdA83EqttdjhoeH6Nm5FcNro5YtN6cKMRsfvQQUFD7Gn9sY37rOR6cMULaQJBAOp6PovxBm93nK3n0zWowiTi9OdGXDtTxeuKTHtBOSxpOVQ3dzpR/Pg3T+/fO2RTuAuByAsR1hVTG0g/upEop/8CQQDcdJHfNckB1F9s1U+Doz7yrFGxHFSGidtTDqSE9oAlQ4YjfMlbtyqA20pfi0mrkV9Wy366QUTsXEF2UNnF07IrAkBuSCCy4SINu0xN3wNP8ZeekcBuJoGqxbQJHHrsXbjuUm9MVOoW3AkHFbzbLTtZ7KZbgyb7TeBLF1N1n8O4Ek8xAkEAvGXmb5HgaO7caf7ViBLPbcXzvl8OoTdYtt9Rm8uo8a+GB/fRgM7ExQAizAoV+Egw6NTZRUUYKMIis4EeyqBCpwJAfDhzfZ13dtGEFI4Tx8+8H73uvC7d+J38+JebYbSpfKNKo7QfCCvfi9PNQM3pWfVS7gZE55OHR9m/8p8KpgBWdQ==");
            return new String(decodedData, "utf-8");
        } catch (Exception ex) {
            System.out.println(ex.toString());
            return null;
        }
    }
}
