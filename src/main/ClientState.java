package com.nexusai.blox_fruits.client;

public final class ClientState {
    private ClientState() {}

    public static String fruitId = "";
    public static int level = 0;
    public static int xp = 0;
    public static int need = 10;
    public static int wallet = 0;

    public static void reset() {
        fruitId = "";
        level = 0;
        xp = 0;
        need = 10;
        wallet = 0;
    }
}
