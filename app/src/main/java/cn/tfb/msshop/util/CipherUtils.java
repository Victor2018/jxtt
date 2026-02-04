package cn.tfb.msshop.util;

import java.net.URLDecoder;
import java.net.URLEncoder;

import cn.tfb.msshop.BuildConfig;
import cn.tfb.msshop.net.encryanddecry.Base64Utils;
import cn.tfb.msshop.net.encryanddecry.RSAUtils;
import cn.tfb.msshop.net.netWork.Network;
import cn.tfb.msshop.ttlibrary.TTConfig;


/**
 * 加解密
 */

public class CipherUtils {


    //测试登陆环境RSA
    private static String text_RSA_key = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDJ69LASbfou/o+QhVNi5gxoeZ5m+8rDxrwgTwRxXArB7LUNisVMe3Iruxc3NKVECZ+uCJxGg+oNx5XvlS0oCXyZx1ZdAJoNoLxB0G9d4rhLbhpNoKgV3yKS4/SkgW/Mwp5LTytRAz1iK+MnU6lgIeQlasNK9iBdQ/YbHI1WNCF1QIDAQAB";
    private static String text_RSA_decryptKey = "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBAMnr0sBJt+i7+j5CFU2LmDGh5nmb7ysPGvCBPBHFcCsHstQ2KxUx7ciu7Fzc0pUQJn64InEaD6g3Hle+VLSgJfJnHVl0Amg2gvEHQb13iuEtuGk2gqBXfIpLj9KSBb8zCnktPK1EDPWIr4ydTqWAh5CVqw0r2IF1D9hscjVY0IXVAgMBAAECgYAw8fb+IWBxC8/W85HSYDoeHc6OP9wzpc+z6L+01xUfeRhCFHdRBe9LrAsjX2u0MlwCb4P5woV1ExdJ0ZsaxY8sysc89Ga2m2d86zAhimgXTYffGlFHdA83EqttdjhoeH6Nm5FcNro5YtN6cKMRsfvQQUFD7Gn9sY37rOR6cMULaQJBAOp6PovxBm93nK3n0zWowiTi9OdGXDtTxeuKTHtBOSxpOVQ3dzpR/Pg3T+/fO2RTuAuByAsR1hVTG0g/upEop/8CQQDcdJHfNckB1F9s1U+Doz7yrFGxHFSGidtTDqSE9oAlQ4YjfMlbtyqA20pfi0mrkV9Wy366QUTsXEF2UNnF07IrAkBuSCCy4SINu0xN3wNP8ZeekcBuJoGqxbQJHHrsXbjuUm9MVOoW3AkHFbzbLTtZ7KZbgyb7TeBLF1N1n8O4Ek8xAkEAvGXmb5HgaO7caf7ViBLPbcXzvl8OoTdYtt9Rm8uo8a+GB/fRgM7ExQAizAoV+Egw6NTZRUUYKMIis4EeyqBCpwJAfDhzfZ13dtGEFI4Tx8+8H73uvC7d+J38+JebYbSpfKNKo7QfCCvfi9PNQM3pWfVS7gZE55OHR9m/8p8KpgBWdQ==";

    //正式环境登陆RSA
    private static String release_RSA_key = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCoHBS/LTQZoCMPvKvei8wvzoS2FM3VGGepFwBkaftLrn2hsG1TnpCsCcc3o6dA6eLjqt+qZ+za7bMNmVNYcx9vjqOAq25JItNEfC4gGF2JQv4Prz0koORuaVZdx0s53tC94nIiyrH84NKjvaR2RfSQoo7Rr5SiwWtUwWPsbnDR/wIDAQAB";
    private static String release_RSA_decryptKey = "MIICeQIBADANBgkqhkiG9w0BAQEFAASCAmMwggJfAgEAAoGBAKgcFL8tNBmgIw+8q96LzC/OhLYUzdUYZ6kXAGRp+0uufaGwbVOekKwJxzejp0Dp4uOq36pn7Nrtsw2ZU1hzH2+Oo4Crbkki00R8LiAYXYlC/g+vPSSg5G5pVl3HSzne0L3iciLKsfzg0qO9pHZF9JCijtGvlKLBa1TBY+xucNH/AgMBAAECgYEAlfGOE8MnAGBURZocloCM3GtQ9fNycEq3UxugDvB041k813Y83WPGWJzUI22GJiE3baggnabanZ98oHmM3Iy6kNiBs2hzn/qj2ksWR3pUyOJ5sWED8uR6j7c2JTgNzGjg64gcW6G6lYqtqSrVnA20ayV2vuLCUqbqAR4L+WLA+jkCQQDzrVw+VM3fpgDe5X0Qiv+vFZW2iGtt3c/PI+lOvifJg3HEEYc6YKNsu80vhcmmIJ/GOoTSDijGWlg4uSjtxHmlAkEAsJxs7nRvpr+ZUxox3zpvKgu7R2lpINGMdZXqGyjT4iuqdLtKF7qhQfB70d7lpclHD8eGrjIgcS1JR2VAWTMj0wJBALtFzbG9vScXzm1/k3lmShCGFzRcbavXH8GDSOgSbkOJuKJGElaENLT5ND1Epe/9/Kz9BlzlMuMWRdz6OIFbUV0CQQCR0/fWRWpTw2z0w3Jeoj9b9mfjJVTa9mwGQ40Uc/fQjsGmtWcOhNnWOp3iwyvYYoQ8sUGx4E4NZZlWTHJ/tMxlAkEAqQF5/idPV4PXVu+pcXUjMZ4fSFG6FBZUaduYkrVLR9lYqhIerSDo5aJxOlOQPbnine1LdaOE++9aIGd8U6uPlg==";


    private static String getRSAKEY(){
        if (Network.isRelease){
            return release_RSA_key;
        }
        return text_RSA_key;
    }

    private static String getRSADecryptKey(){
        if (Network.isRelease){
            return release_RSA_decryptKey;
        }
        return text_RSA_decryptKey;
    }

    public static String Encrypt(String sSrc) throws Exception {
        System.out.println("加密前：" + sSrc);
        byte[] encodedData = RSAUtils.encryptByPublicKey(sSrc.getBytes(), getRSAKEY());
        String str = Base64Utils.encode(encodedData);
        str = URLEncoder.encode(str, "utf-8");
        System.out.println("加密后：" + str);
        return str;
    }

    public static String Decrypt(String sSrc) throws Exception {
        try {
            String str = URLDecoder.decode(sSrc, "utf-8");
            System.out.println("response：" + sSrc);
            byte[] decodedData = RSAUtils.decryptByPrivateKey(Base64Utils.decode(str), getRSADecryptKey());
            return new String(decodedData, "utf-8");
        } catch (Exception ex) {
            System.out.println(ex.toString());
            return null;
        }
    }
}
