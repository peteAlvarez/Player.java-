import java.util.*;
import java.io.*;
import java.lang.*;

//CLASE PLAYER
class Player {
    private String playerName; // Nombre de jugador
    private int wins; //partidas ganadas
    private int draws; // partidas empatadas
    private int losses; // partidas perdidas;

    public Player(String playerName){
        this.playerName = playerName;
        this.wins = 0;
        this.draws = 0;
        this.losses = 0; }

    public Player(){}


    //GET Y SET
    public String getPlayerName(){ return playerName; }
    public int getWins(){ return wins; }
    public int getDraws(){ return draws; }
    public int getLosses() { return losses; }
    public void setPlayer(String Player){ this.playerName = Player; }
    public void setWins( int wins){ this.wins = wins;}
    public void  setDraws(int draws){ this.draws = draws;}
    public void setLosses(int losses){ this.losses = losses;}

    //METODOS CLASE PLAYER
    public void addWin(){ wins++; }
    public void addDraw(){ draws++; }
    public void addLoss(){ losses++; }

    public double winRate(){ //retorna porcentajes de vcitoria perdidas, si no a participado retorna 0
        int partidasTotales= wins+draws+losses;
        if(partidasTotales==0) return 0;
        return (double)wins/partidasTotales; }

    public boolean equals(Object a){
        if(this == a) return true;
        if( a==null || getClass() != a.getClass()) return false;
        Player b= (Player)a;
        return this.playerName.equals(b.playerName); }

    public int hashCode(){ return playerName.hashCode(); }}

//Clase HASH
class HashST <K,V>{
    private int size;
    private LinkedList<Node<K, V>>[] tabla;

    public HashST(int capacidad) {
        tabla = new LinkedList[capacidad]; size = capacidad;
        for (int i = 0; i < capacidad; i++) { tabla[i] = new LinkedList<>(); } }

    private int hash(K key) { return (key.hashCode() & 0x7fffffff) % size; }

    public void put(K key, V value) {
        int i = hash(key);
        for (Node<K, V> node : tabla[i]){
            if (node.key.equals(key)){
                node.value = value;  return; } }
        tabla[i].add(new Node<>(key, value)); }

    public V get(K key) {
        int i = hash(key);
        for (Node<K, V> node : tabla[i]) {
            if (node.key.equals(key)) { return node.value; } } return null; }

    public boolean contains(K key) { return get(key) != null; }

    public Iterable<V> values() {
        LinkedList<V>x = new LinkedList<>();
        for (LinkedList<Node<K, V>> bucket : tabla) {
            for (Node<K, V>node : bucket) { x.add(node.value); } }
        return x; }

    private static class Node<K, V> {
        private K key;
        private V value;

        public Node(K key, V value) {
            this.key = key;
            this.value = value; } } }

//CLASE BST
class BST {
    public static class Node {
        int wins;
        List<String> names;
        Node left, right;

        Node(int wins, String playerName) {
            this.wins = wins; this.names = new ArrayList<>(); this.names.add(playerName); } }

    private Node root;
    public void insert(int wins, String playerName) { root = insert(root, wins, playerName); }
    private Node insert(Node root, int wins, String playerName) {
        if (root == null) return new Node(wins, playerName);
        if (wins < root.wins) {
            root.left = insert(root.left, wins, playerName);
        } else if (wins > root.wins) {
            root.right = insert(root.right, wins, playerName);
        } else {
            root.names.add(playerName);
        } return root; }

    public void remove(int wins, String playerName) { root = remove(root, wins, playerName); }
    private Node remove(Node root, int wins, String playerName) {
        if (root == null) { return null; }
        if (wins < root.wins) { root.left = remove(root.left, wins, playerName);
        } else if (wins > root.wins) { root.right = remove(root.right, wins, playerName);
        } else { root.names.remove(playerName);
            if (root.names.isEmpty()) {
                if (root.left == null) { return root.right; }
                if (root.right == null) { return root.left; }
                Node min = encontrarMin(root.right);
                root.wins = min.wins;
                root.names = min.names;
                root.right = eliminarMin(root.right);
            } }  return root; }

    private Node encontrarMin(Node root){
        while(root.left!=null){ root=root.left; } return root; }

    private Node eliminarMin(Node root){
        if(root.left==null)return root.right;
        root.left=eliminarMin(root.left);
        return root; }

    public List<String>getInRange(int lo, int hi){//retorna una lista de nombres de jugadores que tengan un n° de victorias
        List<String> resultado=new ArrayList<>();   // que esten en el rango establecido
        collect(root,lo,hi,resultado);
        return resultado;//retorna el resultado en orden de menor a mayor n° de vict.
    }

    private void collect(Node root, int lo, int hi, List<String> resultado){//guarda a los jugadores dentro de un rango que se da
        if(root==null)return;
        if(lo < root.wins) collect(root.left,lo,hi,resultado);
        if(lo <= root.wins && root.wins<=hi) resultado.addAll(root.names);
        if(hi > root.wins)  collect(root.right,lo,hi,resultado); }

    public List<String>getSuccessor(int wins){ Node curr=root, successor=null;// se inicializa vacia la variable successor
        while(curr!=null){
            if(curr.wins>wins){
                successor=curr; curr=curr.left;
            }else{ curr=curr.right; } }
        if(successor==null)return new ArrayList<>();// si la variable successor resulta ser nula, retorna una nueva lista de arreglos
        return successor.names;//retorna una lista de nombres de players que tengan mas partidas ganadas que la variable wins
    }}

//CLASE SCOREBOARD
class Scoreboard {
    private BST winTree; //Arbol bin de busqueda, ordena jugadores por victoria , llave= cant victorias y valor=nombre jugador
    private HashST<String, Player> players; // Tabla hash lleva registro de los jugadores
    private int playedGames; // cantidad de partidas jugadas en el sistema

    public Scoreboard() {
        winTree= new BST();
        players= new HashST<>(100); // una capacidad inicial
        playedGames = 0; }

    public Player getPlayer(String name) {
        return players.get(name);
    }

    public void addGameResult(String winnerName, String loserPlayerName, boolean draw){
        if (!players.contains(winnerName) || !players.contains(loserPlayerName)){ //Para evitar fallos, se revisa que existan ambos jugadores
            System.out.println("Uno o ambos jugadores no están registrados."); return; }//
        Player winner = players.get(winnerName);
        Player loser = players.get(loserPlayerName); // inicializacion de las variables de los jugadores, para evitar errores en los ifxd
        //  en caso de empatar, se les suma "Draw" a ambos jugadores
        if(draw){ winner.addDraw(); loser.addDraw();
        }else{ //actualiza el arbol binario añadiendole otra win al ganador(winner)
            winTree.remove(winner.getWins(), winnerName); winner.addWin();
            winTree.insert(winner.getWins(), winnerName); loser.addLoss(); }
        playedGames++; }

    public void registerPlayer(String playerName) {
        if(!players.contains(playerName)){ //Registra a un jugador nuevo y si existe, no hace nada
            players.put(playerName,new Player(playerName));
            winTree.insert(0,playerName); //Jugador nuevo inicia con 0 victorias
        } }

    public boolean checkPlayer(String playerName){ //booleano que retorna true si el jugador ya esta registrado en el sistema
        return players.contains(playerName); }

    public Player[] winRange(int lo, int hi){// retorna arreglo con las estadisticas del jugador en un rango de inicio a fin
        List<String> names= winTree.getInRange(lo,hi);
        List<Player>resultado= new ArrayList<>();
        for(String name:names){
            Player p = players.get(name); //primero se inicializa una variable p del tipo Player, la cual recibe el nombre del jugador y la guarda
            if (p != null) resultado.add(p); }
        return resultado.toArray(new Player[0]); }

    public Player[] winSuccessor(int wins){//metodo que da los jugadores con un numero de victorias que es mayor a "wins"
        List<String>names=winTree.getSuccessor(wins);//
        List<Player>resultado= new ArrayList<>();
        for(String name:names){
            Player p = players.get(name);
            if (p != null) resultado.add(p);
        }  return resultado.toArray(new Player[0]); } }

//CLASE CONECTFOUR
class ConnectFour {
    private char[][]grid;
    private char currentSymbol;
    public static final String RED="\u001B[31m";
    public static final String YELLOW="\u001B[33m";
    public static final String RESET="\u001B[0m";

    public ConnectFour(){
        grid = new char[6][7];
        for(int i=0; i<6; i++){
            for(int j=0; j<7; j++){
                grid[i][j]= ' '; } } currentSymbol= 'X'; }

    //METODO AUXILIAR PARA PROBAR MAIN
    public char getCurrentSymbol(){ return currentSymbol; }
    public boolean makeMove(int z){
        if(z<0 || z >=7) return false;
        for(int i=5; i>=0 ;i--){
            if(grid[i][z]== ' '){
                grid[i][z]=currentSymbol;
                if(currentSymbol=='X'){ currentSymbol='O';
                }else{ currentSymbol='X';} return true; } }
        return false; }

    //Verificar si hay un ganador o un empate
    public String isGameOver(){
        for(int i=0; i<6; i++){
            for(int j=0; j<7; j++){
                char simbolo=grid[i][j];
                if(simbolo== ' ') continue;
                // ahora de manera horizontal ->
                if (j+3<7&& simbolo==grid[i][j+1] && simbolo==grid[i][j+2] && simbolo==grid[i][j+3]){
                    return String.valueOf(simbolo); }
                // de manera vertical
                if(i+3<6 && simbolo==grid[i+1][j] && simbolo==grid[i+2][j]  &&simbolo==grid[i+3][j]){
                    return String.valueOf(simbolo);}
                //diagonnal decreciente
                if(i+3<6 && j+3<7 && simbolo==grid[i+1][j+1] &&simbolo==grid[i+2][j+2]  &&simbolo==grid[i+3][j+3]){
                    return String.valueOf(simbolo); }
                //diagonal creciente
                if(i-3 >=0 && j+3<7&& simbolo==grid[i-1][j+1] && simbolo==grid[i-2][j+2] &&simbolo==grid[i-3][j+3]){
                    return String.valueOf(simbolo); } } }
        //verificamos para el empate
        boolean lleno=true;
        for(int i=0;i< 6; i++){
            for(int j=0; j<7; j++){
                if(grid[i][j]==' ') {//revisa si hay zonas vacías en la tabla
                    lleno = false;
                }}}
        if(lleno){ return "Empate";
        }else{ return "En juego"; } }

    public void printBoard(){//se queda igual, solo printea xd
        for(int i=0; i<6; i++){
            for(int j=0; j<7; j++){
                char simbolo=grid[i][j];
                if(simbolo=='X'){ System.out.print("|"+ RED + "X" + RESET);
                }else if(simbolo=='O'){ System.out.print("|"+ YELLOW + "O" + RESET);
                }else{ System.out.print("| "); } }
            System.out.println("| "); }
        System.out.println("------------------");
        System.out.println(" 0 1 2 3 4 5 6 "); } }

//CLASE GAME
class Game{
    private String status= "IN_PROGRESS";
    private String winnerPlayerName=null;
    private String playerNameA;
    private String playerNameB;
    private ConnectFour connectFour;

    //get y set
    public void setWinnerPlayerName(String winnerPlayerName){this.winnerPlayerName= winnerPlayerName;}
    public void setConnectFour(ConnectFour connectFour) {this.connectFour = connectFour;}
    public String getStatus(){return status;}
    public String getWinnerPlayerName(){return winnerPlayerName;}
    public String getPlayerNameA(){return playerNameA;}
    public String getPlayerNameB(){return playerNameB;}
    public ConnectFour getConnectFour(){return connectFour;}

    public Game(String playerNameA, String playerNameB){
        this.playerNameA= playerNameA;
        this.playerNameB= playerNameB;
        this.status= "IN_PROGRESS"; }

    public Game(){
        this.connectFour= new ConnectFour();
        status="IN_PROGRESS"; }

    public String play(){
        Scanner scanner = new Scanner(System.in);
        System.out.print("Ingrese nombre jugador X: ");
        playerNameA= scanner.nextLine();
        System.out.print("Ingrese nombre jugador O: ");
        playerNameB= scanner.nextLine();
        connectFour= new ConnectFour(); //Aca aeguramos que el tablero este vacio

        while(true){
            boolean sepuede;
            String resultado;
            connectFour.printBoard();
            System.out.print("Ingrese Número de casilla jugador "+playerNameA+": ");
            sepuede=connectFour.makeMove(Integer.parseInt(scanner.nextLine()));

            while(!sepuede){
                System.out.println("No se puede efectuar ese movimiento");
                System.out.println("Intente nuevamente");
                sepuede=connectFour.makeMove(Integer.parseInt(scanner.nextLine())); }
            if(sepuede){ connectFour.printBoard(); }

            resultado= connectFour.isGameOver();
            if(!resultado.equals("En juego")){
                if(resultado.equals("X")){
                    winnerPlayerName= playerNameA; status= "VICTORY";
                }else if(resultado.equals("O")){
                    winnerPlayerName= playerNameB; status= "VICTORY";
                }else{
                    winnerPlayerName= null; status= "DRAW"; }
                break; }

            System.out.print("Ingrese Número de casilla jugador "+ playerNameB+" :");
            sepuede=connectFour.makeMove(Integer.parseInt(scanner.nextLine()));

            while(!sepuede){
                System.out.println("No se puede efectuar ese movimiento");
                System.out.print("Intente nuevamente: ");
                sepuede=connectFour.makeMove(Integer.parseInt(scanner.nextLine())); }
            if(sepuede){ connectFour.printBoard(); }
            resultado=connectFour.isGameOver();
            if(!resultado.equals("En juego")){
                if(resultado.equals("X")){
                    winnerPlayerName= playerNameA; status= "VICTORY";
                }else if(resultado.equals("O")){
                    winnerPlayerName= playerNameB; status= "VICTORY";
                }else{
                    winnerPlayerName= null; status= "DRAW"; }
                break; } }
        if(winnerPlayerName!=null){
            System.out.println("Felicidades, el jugador "+winnerPlayerName + " ha ganado");
        }else{
            System.out.println("Empate"); }
        return winnerPlayerName; } }

public class Main {
    public static void main(String[] args) {


        Game connectfour= new Game();
        String ganador=connectfour.play();


        //esto es aparte, esto es para poder probar los métodos
        Scoreboard scoreboard = new Scoreboard();
        //Registro de jugadores
        scoreboard.registerPlayer("Vicho");
        scoreboard.registerPlayer("Francisco");
        scoreboard.registerPlayer("David");

        //Verifica si los jugadores estan registrados
        System.out.println("Francisco esta registrado? " + scoreboard.checkPlayer("Francisco")); // true
        System.out.println("Jasson esta registrado? " + scoreboard.checkPlayer("Jasson")); // false

        //Busca simular 3 partidas para verificar si se agregan o no
        scoreboard.addGameResult("Francisco", "Vicho", false);
        scoreboard.addGameResult("Francisco", "David", false);
        scoreboard.addGameResult("David", "Vicho", false);
        // Mostrar por el rango de las victorias
        System.out.println("Jugadores ganadores:");
        for (Player p : scoreboard.winRange(1, 2)) {
            System.out.println(p.getPlayerName());
        }
        System.out.println("Sucesor de ganador del ultimo ganador:");
        for (Player p : scoreboard.winSuccessor(0)) {
            System.out.println(p.getPlayerName());
        }
        // Muestra las estadisticas del jugador
        Player francisco = scoreboard.getPlayer("Francisco");
        System.out.println("\nFrancisco: " + francisco.getWins() + " ganadas, " +
                francisco.getLosses() + " perdidas, " +
                francisco.getDraws() + " empates");
    }
}