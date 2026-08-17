import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GameLobby2 {
}

interface Player{
    void joinGame();
    void leaveGame();
    void sendMessage(String message);
    void receiveMessage(String message);
    String getName();
    String getPlayerType();
}

abstract class AbstractPlayer implements Player {
    protected String name;
    protected GameLobby lobby;

    public AbstractPlayer(String name, GameLobby lobby) {
        this.name = name;
        this.lobby = lobby;
    }

    @Override
    public void sendMessage(String message) {

        lobby.sendMessage(message, this);
    }

    @Override
    public void receiveMessage(String message) {
        System.out.printf("[%s] received: \"%s\"\n", name, message);

    }

    public abstract String getPlayerType();

    public abstract String getName();
}

class HumanPlayer extends AbstractPlayer {

    public HumanPlayer(String name, GameLobby lobby) {
        super(name, lobby);
    }

    @Override
    public void joinGame() {
        lobby.registerPlayer(this);
    }

    @Override
    public void leaveGame() {
        lobby.removePlayer(this);
    }

    @Override
    public String getPlayerType() {
        return "HumanPlayer";
    }

    @Override
    public String getName() {
        return name;
    }
}
class AIPlayer extends AbstractPlayer {
    public AIPlayer(String name, GameLobby lobby) {
        super(name, lobby);
    }

    @Override
    public void joinGame() {
        lobby.registerPlayer(this);
    }

    @Override
    public void leaveGame() {
        lobby.removePlayer(this);
    }

    @Override
    public String getPlayerType() {
        return "AIPlayer";
    }

    @Override
    public String getName() {
        return name;
    }
}
class Spectator extends AbstractPlayer {
    public Spectator(String name, GameLobby lobby) {
        super(name, lobby);
    }

    @Override
    public void joinGame() {
        lobby.registerPlayer(this);

    }

    @Override
    public void leaveGame() {
        lobby.removePlayer(this);

    }

    @Override
    public String getPlayerType() {
        return "Spectator";
    }

    @Override
    public String getName() {
        return name;
    }
}

class AdminPlayer extends AbstractPlayer {
    public AdminPlayer(String name, GameLobby lobby) {
        super(name, lobby);
    }

    @Override
    public String getPlayerType() {
        return "AdminPlayer";
    }

    @Override
    public void joinGame() {
        lobby.registerPlayer(this);
    }

    @Override
    public void leaveGame() {
        lobby.removePlayer(this);

    }

    @Override
    public String getName() {
        return name;
    }

    public void kickPlayer(String name) {
        lobby.kickPlayer(name, this);
    }
}

class GameLobby{
    private List<Player> players;

    GameLobby(){
        players = new ArrayList<>();
    }

    void registerPlayer(Player player){
        if (!(players.contains(player))) {
            players.add(player);
            System.out.printf("[GameLobby] %s %s has joined the lobby.\n", player.getPlayerType(), player.getName());
        }
    }

    void removePlayer(Player player){

        System.out.printf("[GameLobby] %s %s has left the lobby.\n", player.getPlayerType(), player.getName());
        players.remove(player);

    }

    void sendMessage(String message, Player sender){
        if (!Objects.equals(sender.getPlayerType(), "Spectator")) {
            System.out.printf("[%s] sends: \"%s\"\n", sender.getName(), message);
            System.out.printf("[GameLobby] Message from %s: \"%s\"\n", sender.getName(), message);
            for (Player player : players) {
                if (player != sender) player.receiveMessage(message);
            }
        }
        else{
            System.out.println("[GameLobby] Spectators cannot send messages.");
        }
    }

    void startMatch(){
        int count = 0;
        for(Player player: players){
            if (Objects.equals(player.getPlayerType(), "HumanPlayer") || Objects.equals(player.getPlayerType(), "AIPlayer")){
                count++;
            }
        }
        if (count < 2){
            System.out.print("[GameLobby] Not enough players to start a match.");
        }
        else{
            List<String> names = new ArrayList<>();
            System.out.print("[GameLobby] Starting game with players: ");
            for (Player player: players){
                if (Objects.equals(player.getPlayerType(), "HumanPlayer") || Objects.equals(player.getPlayerType(), "AIPlayer")){
                    names.add(player.getName());
                }
            }
            System.out.print(String.join(", ", names));
        }

        System.out.print("\n");
    }

    void kickPlayer(String name, AdminPlayer admin){
        boolean found = false;
        for (Player player: players){
            if (Objects.equals(name, player.getName()) && !(Objects.equals("AdminPlayer", player.getPlayerType()))){
                System.out.printf("[GameLobby] Admin %s kicked %s %s from the lobby.\n", admin.getName(), player.getPlayerType(), player.getName());
                removePlayer(player);
                found = true;
                break;
            }
        }
        if (!found) System.out.printf("[GameLobby] Player %s not found.\n", name);
    }
}

class PlayerFactory {
    public static Player createPlayer(String type, String name, GameLobby lobby) {
        switch (type.toLowerCase()) {
            case "human":
                return new HumanPlayer(name, lobby);
            case "ai":
                return new AIPlayer(name, lobby);
            case "spectator":
                return new Spectator(name, lobby);
            case "admin":
                return new AdminPlayer(name, lobby);
            default:
                return null;
        }
    }
}
