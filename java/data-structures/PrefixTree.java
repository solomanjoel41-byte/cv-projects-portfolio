import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class PrefixTree {
    TrieNode root;

    PrefixTree(){
        root = new TrieNode();
    }

    public void insert(String word){
        char[] wordChars = word.toCharArray();
        TrieNode currNode = root;
        for (char ch: wordChars){
            if (!currNode.getChildren().containsKey(ch)) {
                currNode.getChildren().put(ch, new TrieNode(ch));
            }
            currNode = currNode.getChildren().get(ch);
        }
        currNode.markAsLeaf();
    }

    public boolean search(String word){
        TrieNode currNode = root;

        for (char ch: word.toCharArray()) {
            if (!currNode.getChildren().containsKey(ch)) {
                return false;
            }
            currNode = currNode.getChildren().get(ch);
        }
        return currNode.isLeaf();
    }

    public boolean startsWith(String prefix){
        TrieNode currNode = root;

        for (char ch: prefix.toCharArray()) {
            if (!currNode.getChildren().containsKey(ch)) {
                return false;
            }
            currNode = currNode.getChildren().get(ch);
        }
        return true;
    }

    public void traverse() {
        traverse0(root, "  ");
    }

    private void traverse0(TrieNode node, String space) {
        for (Map.Entry<Character, TrieNode> entry: node.getChildren().entrySet()) {
            TrieNode child = entry.getValue();

            System.out.print(space + "└── " + entry.getKey());
            if (child.isLeaf()) System.out.print(" (end)");
            System.out.println();

            traverse0(child, space + "  ");
        }
    }
}

class TrieNode{
    private char ch;
    private Map<Character, TrieNode> children;
    private boolean flag;


    public TrieNode(char ch){
        this.ch = ch;
        this.children = new HashMap<>();
        this.flag = false;
    }

    public TrieNode(){
        this.children = new HashMap<>();
        this.flag = false;
    }

    public void markAsLeaf(){
        flag = true;
    }

    public boolean isLeaf(){
        return flag;
    }

    public Map<Character, TrieNode> getChildren() {
        return children;
    }
}
