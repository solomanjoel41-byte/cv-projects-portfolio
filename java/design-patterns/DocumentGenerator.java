import java.util.*;

interface Reader{
    Scanner scanner = new Scanner(System.in);
}

abstract class Document implements Reader {
    protected List<String> content = new ArrayList<>();

    public final void generateDocument() {
        createHeader();
        createBody();
        createFooter();
        printDocument();
    }

    private void createHeader() {
        System.out.print("Enter company name: ");
        String companyName = scanner.nextLine();
        if (companyName.isEmpty()) throw new IllegalArgumentException("Error: Company name cannot be empty.");

        System.out.print("Enter date (DD/MM/YYYY): ");
        String date = scanner.nextLine();
        if (date.isEmpty()) throw new IllegalArgumentException("Error: Date cannot be empty.");

        // Add lines to the document
        content.add("Company: " + companyName);
        content.add("Date: " + date);
    }

    abstract void createBody();

    private void createFooter(){

        String type = getType();
        if (Objects.equals(type, "REPORT")) {
            content.add("Reviewed by: Management Department");
        }
        else{
            content.add("Prepared by: AutoDoc System");
            content.add("Document Type: " + type);
        }
    }

    private void printDocument(){
        System.out.println("\n=== Printing Document ===");
        System.out.printf("=== %s ===\n", getType());
        for (String line: content){
            System.out.println(line);
        }
        System.out.println("=========================");
    }

    abstract String getType();


}

class Invoice extends Document{
    private double total;
    Invoice(){
        generateDocument();
    }

    @Override
    void createBody() {
        System.out.print("Enter total amount: ");
        try {
            total = Double.parseDouble(scanner.nextLine());
        }catch (NumberFormatException e) {throw new NumberFormatException("Error: Total amount must be numeric.");}

        if (total <= 0) throw new IllegalArgumentException("Error: Total amount must be positive.");
        content.add(String.format("Total Due: €%.1f", total));
    }

    @Override
    String getType() {
        return "INVOICE";
    }
}

class Report extends Document{
    private String summary;

    Report(){
        generateDocument();
    }

    @Override
    void createBody() {
        System.out.print("Enter report summary: ");
        summary = scanner.nextLine();
        if (summary.isEmpty()){
            System.out.println("Warning: Summary is empty.");
        }
        content.add("Report Summary: " + summary);
    }

    @Override
    String getType() {
        return "REPORT";
    }
}

class Receipt extends Document{
    private double amount;
    private int numberOfItems;

    Receipt(){
        generateDocument();
    }

    @Override
    void createBody() {
        System.out.print("Enter amount paid: ");
        try {
            amount = Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {throw new NumberFormatException("Error: Total amount must be numeric.");}
        if (amount <= 0) throw new IllegalArgumentException("Error: Amount paid must be positive.");

        System.out.print("Enter number of items: ");
        numberOfItems = Integer.parseInt(scanner.nextLine());
        if (numberOfItems <= 0) throw new IllegalArgumentException("Error: Items count must be positive.");

        content.add(String.format("Total Paid: €%.1f", amount));
        content.add("Items Purchased: " + numberOfItems);
        try {
            content.add(String.format("Price per Item: €%.1f", amount / numberOfItems));

        }catch (ArithmeticException e){ throw new ArithmeticException("Error: Cannot divide by zero.");
        }
    }
    @Override
    String getType() {
        return "RECEIPT";
    }
}

public class DocumentGenerator implements Reader {
    public static void main(String[] args) {
        try {
            System.out.println("Choose document type: (INV) Invoice, (REP) Report, (REC) Receipt");
            String choice = scanner.nextLine();
            Document document;
            switch (choice) {
                case "INV":
                    document = new Invoice();
                    break;
                case "REP":
                    document = new Report();

                    break;
                case "REC":
                    document = new Receipt();
                    break;
                default:
                    throw new IllegalArgumentException("Invalid choice. Exiting.");
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }
}