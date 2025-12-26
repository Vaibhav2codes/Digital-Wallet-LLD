import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DigitalWallet walletSystem = new DigitalWallet();

        System.out.println("Digital Wallet System Started.");
        System.out.println("Enter commands. Type Exit to quit.");
        //if u want to test without putting input
//        String[] sample = new String[]{
//                "CreateWallet Harry 100",
//                "CreateWallet Ron 95.7",
//                "CreateWallet Hermione 104",
//                "CreateWallet Albus 200",
//                "CreateWallet Draco 500",
//                "Overview",
//                "TransferMoney Albus Draco 30",
//                "TransferMoney Hermione Harry 2",
//                "TransferMoney Albus Ron 5",
//                "Overview",
//                "Statement Harry",
//                "Statement Albus",
//                "Offer2",
//                "Overview",
//                "FixedDeposit Harry 50",
//                "TransferMoney Ron Harry 1",
//                "TransferMoney Harry Draco 2",
//                "TransferMoney Harry Ron 1",
//                "TransferMoney Harry Albus 1",
//                "TransferMoney Hermione Harry 1",
//                "Overview"
//        };
//        for (String cmd : sample) {
//            System.out.println("> " + cmd);
//            walletSystem.processCommand(cmd);
//        }
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            walletSystem.processCommand(line);
        }
    }
}
