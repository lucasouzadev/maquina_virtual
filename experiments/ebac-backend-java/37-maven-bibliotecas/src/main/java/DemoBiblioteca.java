import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;

public class DemoBiblioteca {
    public static void main(String[] args) {
        String texto = StringUtils.capitalize("java com biblioteca");
        System.out.println(texto);
        System.out.println("SHA-256: " + DigestUtils.sha256Hex(texto));
    }
}
