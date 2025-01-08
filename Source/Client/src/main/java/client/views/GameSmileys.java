package client.views;

public enum GameSmileys {
	
    MY_PLAYER("\uD83E\uDDDA"),  // 🧚 Player emoji
    ENEMY("\uD83D\uDC7E"),  // 👾 Enemy emoji
    MY_TREASURE("\uD83D\uDC8E"),  // 💎 Treasure emoji
    COLLECTED_TREASURE("\u2705"),  // ✅ Collected treasure emoji
    MY_FORT("\uD83C\uDFF0"),  // 🏰 Player's fort emoji
    ENEMY_FORT("\uD83D\uDEA9"),  // 🚩 Enemy's fort emoji
	BOTH_PLAYERS_ON_THE_SAME_FIELD("\uD83D\uDCA5") ;  //  💥

    private final String emoji;

    GameSmileys(String emoji) {
        this.emoji = emoji;
    }

    public String getEmoji() {
        return emoji;
    }
}
