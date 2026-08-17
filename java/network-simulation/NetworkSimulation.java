import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.lang.Math;
import java.util.Scanner;

public class NetworkSimulation {
    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        Network network = new Network();

        while (scanner.hasNextLine()){
            String command = scanner.nextLine().trim();
            if (command.isEmpty()){
                continue;
            }

            if (command.equals("MOVE_CLIENT")){
                String phone_number = scanner.nextLine().trim();
                int new_x = Integer.parseInt(scanner.nextLine().trim());
                int new_y = Integer.parseInt(scanner.nextLine().trim());

                network.moveClient(phone_number, new_x, new_y);
            }
            else if (command.equals("CHANGE_OPERATOR")) {
                String phone_number = scanner.nextLine().trim();
                String new_operator_name = scanner.nextLine().trim();

                network.changeOperator(phone_number, new_operator_name);
            }
            else if(command.equals("TOWER_CLIENT_COUNT")){
                String tower_id = scanner.nextLine().trim();
                int count = network.towerClientCount(tower_id);
                System.out.println(count);
            }
            else if (command.equals("OPERATOR_SUBSCRIBER_COUNT")){
                String operator_name = scanner.nextLine().trim();
                int count = network.operatorClientCount(operator_name);
                System.out.println(count);
            }
            else if (command.equals("ADD_CLIENT")){
                String phone_number = scanner.nextLine().trim();
                String operator_name = scanner.nextLine().trim();
                int x = Integer.parseInt(scanner.nextLine().trim());
                int y = Integer.parseInt(scanner.nextLine().trim());

                network.addClient(phone_number, operator_name, x, y);
            }
            else if (command.equals("REMOVE_CLIENT")){
                String phone_number = scanner.nextLine().trim();

                network.removeClient(phone_number);
            }
            else if (command.equals("ADD_TOWER")){
                String tower_id = scanner.nextLine().trim();
                int x = Integer.parseInt(scanner.nextLine().trim());
                int y = Integer.parseInt(scanner.nextLine().trim());
                int coverage_radius = Integer.parseInt(scanner.nextLine().trim());

                network.addTower(tower_id, x, y, coverage_radius);
            }
            else if (command.equals("REGISTER_OPERATOR_TOWER")){
                String operator_name = scanner.nextLine().trim();
                String tower_id = scanner.nextLine().trim();

                network.registerTower(operator_name, tower_id);
            }
            else if (command.equals("REMOVE_TOWER")){
                String tower_id = scanner.nextLine().trim();

                network.removeTower(tower_id);
            }
            else if (command.equals("NO_SIGNAL_COUNT")){
                System.out.print(network.noSignalCount());
            }
            else if (command.equals("ADD_OPERATOR")){
                String operator_name = scanner.nextLine().trim();

                network.addOperator(operator_name);
            }
        }
        scanner.close();
    }
}

class CellTower{
    // Intialisation
    private String ID;
    List <Integer> coordinates;
    private int coverage_radius;
    private List<Operator> operators;

    public CellTower(){
        this.ID = "";
        this.coordinates = new ArrayList<Integer>(List.of(-1, -1));
        this.coverage_radius = -1;
        this.operators = new ArrayList<>();
    }

    public CellTower(String ID, int x, int y, int coverage_radius){
        this.ID = ID;
        this.coverage_radius = coverage_radius;
        this.coordinates = new ArrayList<Integer>(List.of(x, y));
        this.operators = new ArrayList<>();
    }

    public String getTower() {return ID;}

    public int getCoverage_radius() {
        return coverage_radius;
    }

    public List<Integer> getCoordinates(){
        return new ArrayList<Integer>(coordinates);
    }

    public void setCoordinates(List<Integer> coordinates) {
        this.coordinates = coordinates;
    }

    public List<Operator> getOperators() {
        return new ArrayList<Operator>(operators);
    }

    public void addOperator(Operator operator) {
        if (!(operators.contains(operator))) this.operators.add(operator);
    }
}

class Operator{
    private String name;
    private List<Client> list_of_clients;
    private List<CellTower> list_of_towers;

    public Operator() {
        this.name = "";
        this.list_of_clients = new ArrayList<Client>();
        this.list_of_towers = new ArrayList<CellTower>();
    }

    public Operator(String name) {
        this.name = name;
        this.list_of_clients = new ArrayList<Client>();
        this.list_of_towers = new ArrayList<CellTower>();
    }

    public String getOperator() {
        return name;
    }

    public List<CellTower> getList_of_towers() {
        return new ArrayList<CellTower>(list_of_towers);
    }

    public void addClient(Client client){
        this.list_of_clients.add(client);
    }

    public void removeTower(CellTower tower){
        int index = list_of_towers.indexOf(tower);
        if (index != -1) list_of_towers.remove(tower);
    }

    public void addTower(CellTower tower){
        this.list_of_towers.add(tower);
    }

    public void removeClient(Client client){
        int index = list_of_clients.indexOf(client);
        if (index != -1) list_of_clients.remove(index);
    }

    public List<Client> getList_of_clients() {
        return new ArrayList<Client>(list_of_clients);
    }

    public void setList_of_clients(List<Client> list_of_clients) {
        this.list_of_clients = list_of_clients;
    }
}

class Client{
    private String phone_number;
    List <Integer> coordinates;
    private Operator operator;
    private CellTower tower;

    public Client(){
        this.phone_number = "";
        this.coordinates = new ArrayList<Integer>(List.of(-1, -1));
        this.operator = new Operator();
    }

    public Client(String phone_number, int x, int y, Operator operator){
        this.phone_number = phone_number;
        this.coordinates = new ArrayList<Integer>(List.of(x, y));
        this.operator = operator;
        this.tower = null;
    }

    public Client(String phone_number, int x, int y, Operator operator, CellTower tower){
        this.phone_number = phone_number;
        this.coordinates = new ArrayList<Integer>(List.of(x, y));
        this.operator = operator;
        this.tower = tower;
    }

    public void changeLocation(int new_x, int new_y){
        this.coordinates = new ArrayList<Integer>(List.of(new_x, new_y));
    }

    public String getClient() {
        return phone_number;
    }

    public List<Integer> getCoordinates() {
        return new ArrayList<Integer>(coordinates);
    }

    public Operator getOperator(){
        return operator;
    }

    public void setOperator(Operator operator){
        this.operator = operator;
    }

    public CellTower getTower() {
        return tower;
    }

    public void setTower(CellTower tower) {
        this.tower = tower;
    }
}

class Network{
    private List<Operator> operators;
    private List<Client> clients;
    private List<CellTower> towers;

    public Network(){
        this.operators = new ArrayList<Operator>();
        this.clients = new ArrayList<Client>();
        this.towers = new ArrayList<CellTower>();
    }

    public void findNearest(Client client, List<CellTower> towers) {

        double closest = Double.MAX_VALUE;
        CellTower bestTower = null;
        int min_clients = 0;
        for (CellTower tower: towers) {

            if (!(tower.getOperators().contains(client.getOperator()))) continue;

            double distance = distanceBetween(client.getCoordinates(), tower.getCoordinates());

            if (distance <= tower.getCoverage_radius()) {
                if (bestTower == null) {
                    bestTower = tower;
                    min_clients = towerClients(tower).size();
                    closest = distance;
                }

                else {

                    if (distance < closest){
                        bestTower = tower;
                        closest = distance;
                    } else if (distance == closest) {
                        List<Client> clientList = towerClients(tower);
                        if (clientList.size() < min_clients) {
                            bestTower = tower;
                            min_clients = clientList.size();
                        }
                    }
                }
            }
        }

        client.setTower(bestTower);

    }

    public List<Client> towerClients(CellTower tower){
        List<Client> clientList = new ArrayList<Client>();
        for(Client client: clients){
            if (tower == client.getTower()){
                clientList.add(client);
            }
        }
        return clientList;
    }
    // MOVE_CLIENT
    public void moveClient(String phone_number, int new_x, int new_y) {
        Client client = findClient(phone_number);
        if (client == null) return;
        client.changeLocation(new_x, new_y);
        findNearest(client, client.getOperator().getList_of_towers());
    }

    public Operator clientOperator(Client client){
        for (Operator operator: operators){
            if (operator.getList_of_clients().contains(client))
                return operator;
        }
        return null;
    }

    public void addClientOperator(Client client, Operator operator){
        if (!(operator.getList_of_clients().contains(client))) {
            operator.addClient(client);
        }
    }
    // CHANGE_OPERATOR
    public void changeOperator(String phone_number, String new_operator_name){
        Client client = findClient(phone_number);
        if (client == null) return;
        Operator old_operator = client.getOperator();
        Operator new_operator = findOperator(new_operator_name);
        if(new_operator == null) return;
        List<CellTower> new_towers = new_operator.getList_of_towers();

        client.setOperator(new_operator);
        if (!(new_towers.contains(client.getTower()))){
            findNearest(client, new_towers);
        }
        old_operator.removeClient(client);
        new_operator.addClient(client);

    }
    // TOWER_CLIENT_COUNT
    public int towerClientCount(String tower_id){
        CellTower tower = findTower(tower_id);
        if (tower == null) return 0;
        return towerClients(tower).size();
    }

    //OPERATOR_SUBSCRIBER_COUNT
    public int operatorClientCount(String operator_name){
        Operator operator = findOperator(operator_name);
        if (operator == null) return 0;
        return operator.getList_of_clients().size();
    }

    // ADD_CLIENT
    public void addClient(String phone_number, String operator_name, int x, int y){
        Operator operator = findOperator(operator_name);
        if (operator == null) return;
        Client client = new Client(phone_number, x, y, operator);
        operator.addClient(client);
        findNearest(client, operator.getList_of_towers());
        clients.add(client);
    }

    //REMOVE_CLIENT
    public void removeClient(String phone_number){
        Client client = findClient(phone_number);
        if (client == null) return;
        client.getOperator().removeClient(client);
        clients.remove(client);
    }

    //ADD_TOWER
    public void addTower(String tower_id, int x, int y, int coverage_radius){
        CellTower tower = new CellTower(tower_id, x, y, coverage_radius);
        towers.add(tower);
    }

    //REGISTER_OPERATOR_NAME
    public void registerTower(String operator_name, String tower_id){
        CellTower tower = findTower(tower_id);
        if (tower == null) return;
        Operator operator = findOperator(operator_name);
        if (operator == null) return;
        tower.addOperator(operator);
        operator.addTower(tower);
    }

    //REMOVE_TOWER
    public void removeTower(String tower_id){
        CellTower tower = findTower(tower_id);
        if (tower == null) return;
        List<Operator> operatort = tower.getOperators();

        for (Operator operator: operatort)
            operator.removeTower(tower);
        towers.remove(tower);
        for (Client client: towerClients(tower)){
            findNearest(client, client.getOperator().getList_of_towers());
        }
    }

    //NO_SIGNAL_COUNT
    public String noSignalCount(){
        String result = "";
        for (Operator operator: operators) {
            int count = 0;
            List<Client> clientList = operator.getList_of_clients();
            for (Client client : clientList) {
                if (client.getTower() == null) count++;
            }
            result += operator.getOperator() + ": " + String.valueOf(count) + " phones without signal.\n";
        }
        return result;
    }

    //ADD_OPERATOR
    public void addOperator(String operator_name){
        Operator operator = new Operator(operator_name);
        operators.add(operator);
    }

    public Client findClient(String phone_number){
        for (Client client: clients){
            if (Objects.equals(client.getClient(), phone_number)) return client;
        }
        return null;
    }

    public Operator findOperator(String name){
        for (Operator operator: operators){
            if (Objects.equals(operator.getOperator(), name)) return operator;
        }
        return null;
    }

    public CellTower findTower(String ID){
        for (CellTower tower: towers){
            if (Objects.equals(tower.getTower(), ID)) return tower;
        }
        return null;
    }

    public double distanceBetween(List<Integer> c1, List<Integer> c2){
        int x1 = c1.getFirst();
        int y1 = c1.getLast();

        int x2 = c2.getFirst();
        int y2 = c2.getLast();

        int d1 = x2 - x1;
        int d2 = y2 - y1;

        return Math.sqrt((d1 * d1) + (d2 * d2));
    }
}
