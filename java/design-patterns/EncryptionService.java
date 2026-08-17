import java.util.Base64;

public class EncryptionService {
    private EncryptionStrategy strategy;

    public void setEncryptionStrategy(EncryptionStrategy strategy){
        this.strategy = strategy;
    }
    public String encrypt(String text){
        return strategy.encrypt(text);
    }
}

interface EncryptionStrategy{
    String encrypt(String text);
}

class CaesarCipherEncryption implements EncryptionStrategy{

    private final int shift;

    public CaesarCipherEncryption(int shift) {
        this.shift = shift;
    }

    @Override
    public String encrypt(String text) {
        StringBuilder result = new StringBuilder();
        for (char ch : text.toCharArray()) {
            if (Character.isLetter(ch)) {
                char base = Character.isLowerCase(ch) ? 'a' : 'A';
                ch = (char) ((ch - base + shift) % 26 + base);
            }
            result.append(ch);
        }
        return result.toString();
    }
}
class Base64Encryption implements EncryptionStrategy{
    @Override
    public String encrypt(String text) {
        return Base64.getEncoder().encodeToString(text.getBytes());
    }
}
class XOREncryption implements EncryptionStrategy{

    private final char key;

    XOREncryption(char key) {
        this.key = key;
    }

    @Override
    public String encrypt(String text) {
        StringBuilder result = new StringBuilder();
        for (char ch : text.toCharArray()) {
            result.append((char) (ch ^ key));
        }
        return result.toString();
    }
}
class ReverseStringEncryption implements EncryptionStrategy{
    @Override
    public String encrypt(String text) {
        return new StringBuilder(text).reverse().toString();
    }
}
class DuplicateCharacterEncryption implements EncryptionStrategy{
    @Override
    public String encrypt(String text) {
        StringBuilder result = new StringBuilder();
        for (char ch: text.toCharArray()){
            result.append(ch);
            result.append(ch);
        }

        return result.toString();
    }
}

