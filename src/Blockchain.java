import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class Blockchain {
    public static ArrayList<Block> blockchain = new ArrayList<Block>();
    public static int difficulty = 4;
    public static final String CHAIN_FILE = "blockchain.txt";

    public static void main(String[] args) {
        if (loadBlockchainFromFile(CHAIN_FILE)) {
            System.out.println("Loaded blockchain from " + CHAIN_FILE);
        } else {
            System.out.println("No saved blockchain found. Creating a new one...");
            createSampleChain();
            saveBlockchainToFile(CHAIN_FILE);
        }

        printBlockchain();
        System.out.println("Chain valid: " + isChainValid());

        promptAndAddBlock();
    }

    public static void createSampleChain() {
        blockchain.clear();

        blockchain.add(new Block("Genesis", "0"));
        System.out.println("Trying to Mine block 1... ");
        blockchain.get(0).mineBlock(difficulty);

        blockchain.add(new Block("Second Block", blockchain.get(blockchain.size() - 1).hash));
        blockchain.get(1).mineBlock(difficulty);

        blockchain.add(new Block("Third Block", blockchain.get(blockchain.size() - 1).hash));
        blockchain.get(2).mineBlock(difficulty);
    }

    public static void addBlock(String data) {
        String previousHash = blockchain.isEmpty() ? "0" : blockchain.get(blockchain.size() - 1).hash;
        Block newBlock = new Block(data, previousHash);
        newBlock.mineBlock(difficulty);
        blockchain.add(newBlock);
    }

    public static void printBlockchain() {
        for (int i = 0; i < blockchain.size(); i++) {
            Block block = blockchain.get(i);
            System.out.println("Block " + i);
            System.out.println("Hash: " + block.hash);
            System.out.println("Previous Hash: " + block.previousHash);
            System.out.println("Data: " + block.data);
            System.out.println("TimeStamp: " + block.timeStamp);
            System.out.println();
        }
    }

    public static boolean isChainValid() {
        if (blockchain.isEmpty()) {
            return true;
        }

        String target = new String(new char[difficulty]).replace('\0', '0');
        for (int i = 0; i < blockchain.size(); i++) {
            Block currentBlock = blockchain.get(i);

            if (!currentBlock.hash.equals(currentBlock.calculateHash())) {
                System.out.println("Current hash is invalid at block index " + i);
                return false;
            }

            if (!currentBlock.hash.startsWith(target)) {
                System.out.println("Proof-of-work invalid at block index " + i);
                return false;
            }

            if (i == 0) {
                if (!"0".equals(currentBlock.previousHash)) {
                    System.out.println("Genesis block previousHash should be 0");
                    return false;
                }
            } else {
                Block previousBlock = blockchain.get(i - 1);
                if (!previousBlock.hash.equals(currentBlock.previousHash)) {
                    System.out.println("Previous hash mismatch at block index " + i);
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean saveBlockchainToFile(String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Block block : blockchain) {
                writer.write(block.toStorageLine());
                writer.newLine();
            }
            System.out.println("Blockchain saved to " + filePath);
            return true;
        } catch (IOException e) {
            System.out.println("Could not save blockchain: " + e.getMessage());
            return false;
        }
    }

    public static boolean loadBlockchainFromFile(String filePath) {
        blockchain.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                blockchain.add(Block.fromStorageLine(trimmed));
            }
        } catch (IOException e) {
            return false;
        } catch (RuntimeException e) {
            System.out.println("Could not load blockchain: " + e.getMessage());
            blockchain.clear();
            return false;
        }

        if (blockchain.isEmpty()) {
            return false;
        }

        return true;
    }

    public static void promptAndAddBlock() {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Add a new block and save it? (y/n): ");
            String answer = scanner.nextLine().trim();

            if (!answer.equalsIgnoreCase("y")) {
                return;
            }

            System.out.print("Enter data for the new block: ");
            String data = scanner.nextLine().trim();

            if (data.isEmpty()) {
                System.out.println("Empty data, block was not added.");
                return;
            }

            addBlock(data);
            saveBlockchainToFile(CHAIN_FILE);
            System.out.println("Updated chain valid: " + isChainValid());
        }
    }
}
