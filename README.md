## Simple Java Blockchain (Beginner Project)

This project is a simple blockchain representation in Java.

It now includes:
- Basic proof-of-work mining
- Chain validation checks
- Plain `.txt` file persistence (`blockchain.txt`)
- Optional console input to add one new block

## Project Files

- `src/Block.java`: block model + SHA-256 + text serialization
- `src/Blockchain.java`: chain operations, validation, and file I/O
- `blockchain.txt`: saved blocks (created automatically after first run)

## How To Run

From the `simple_blockchain` folder:

```powershell
javac -d bin src\*.java
java -cp bin Blockchain
```

## What Happens On Run

1. The app tries to load `blockchain.txt`.
2. If not found, it creates and mines a small sample chain.
3. It prints all blocks and validates the chain.
4. It asks if you want to add a new block.

If you type `y`, it mines the new block and saves the file again.

## `blockchain.txt` Format

Each line is one block:

```text
hash|previousHash|timestamp|nonce|base64Data
```

`data` is stored as Base64 so special characters are safe in text format.

## Easy Next Improvements (Still Simple)

- Add a menu loop: add block / show chain / validate / exit
- Add a tiny tamper test option to see validation fail intentionally
- Save `difficulty` in a config file (`config.txt`)
