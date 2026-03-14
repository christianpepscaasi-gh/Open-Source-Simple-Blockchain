import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

public class Block {

    public String hash;
    public String previousHash;
    public String data;
    public long timeStamp;
    public int nonce;

    public Block(String data, String previousHash) {
        this.data = data;
        this.previousHash = previousHash;
        this.timeStamp = new Date().getTime();
        this.hash = calculateHash();
    }

    public Block(String data, String previousHash, long timeStamp, int nonce, String hash) {
        this.data = data;
        this.previousHash = previousHash;
        this.timeStamp = timeStamp;
        this.nonce = nonce;
        this.hash = hash;
    }

    public String calculateHash() {
        String input = previousHash + Long.toString(timeStamp) + Integer.toString(nonce) + data;
        return applySha256(input);
    }

    public void mineBlock(int difficulty) {
        String target = new String(new char[difficulty]).replace('\0', '0');
        while (!hash.startsWith(target)) {
            nonce++;
            hash = calculateHash();
        }
        System.out.println("Block Mined!!! : " + hash);
    }

    public static String applySha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (int i = 0; i < hash.length; i++) {
                String hex = Integer.toHexString(0xff & hash[i]);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String toStorageLine() {
        String encodedData = Base64.getEncoder().encodeToString(data.getBytes(StandardCharsets.UTF_8));
        return hash + "|" + previousHash + "|" + timeStamp + "|" + nonce + "|" + encodedData;
    }

    public static Block fromStorageLine(String line) {
        String[] parts = line.split("\\|", 5);
        if (parts.length != 5) {
            throw new IllegalArgumentException("Invalid block data line: " + line);
        }

        String hash = parts[0];
        String previousHash = parts[1];
        long timeStamp = Long.parseLong(parts[2]);
        int nonce = Integer.parseInt(parts[3]);
        String data = new String(Base64.getDecoder().decode(parts[4]), StandardCharsets.UTF_8);

        Block block = new Block(data, previousHash, timeStamp, nonce, hash);
        if (!block.calculateHash().equals(hash)) {
            throw new IllegalArgumentException("Stored hash does not match block contents");
        }

        return block;
    }
}
