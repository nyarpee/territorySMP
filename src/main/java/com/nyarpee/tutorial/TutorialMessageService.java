package com.nyarpee.tutorial;

import com.nyarpee.player.PlayerProfile;
import com.nyarpee.player.PlayerProfileManager;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TutorialMessageService {

    private static final long LINE_DELAY_TICKS = 18L;

    private final JavaPlugin plugin;
    private final PlayerProfileManager playerProfileManager;
    private final Map<UUID, Integer> nextLineIndexes = new HashMap<>();
    private final Map<UUID, Integer> messageSessions = new HashMap<>();

    public TutorialMessageService(
            JavaPlugin plugin,
            PlayerProfileManager playerProfileManager
    ) {
        this.plugin = plugin;
        this.playerProfileManager = playerProfileManager;
    }

    public void sendJoinGuide(Player player) {
        if (isHidden(player)) {
            return;
        }

        sendManualGuide(player);
    }

    public void sendBadgeGuide(Player player) {
        beginSlowMessages(player);

        if (isJapanese(player)) {
            sendLines(player, japaneseQuickBadgeGuide());
            return;
        }

        sendLines(player, englishQuickBadgeGuide());
    }

    public void sendManualGuide(Player player) {
        beginSlowMessages(player);
        sendLines(player, isJapanese(player) ? japaneseJoinGuide() : englishJoinGuide());
    }

    public void sendTerritoryGuide(Player player) {
        beginSlowMessages(player);
        sendLines(player, isJapanese(player) ? japaneseTerritoryGuide() : englishTerritoryGuide());
    }

    public void sendTeamGuide(Player player) {
        beginSlowMessages(player);
        sendLines(player, isJapanese(player) ? japaneseTeamGuide() : englishTeamGuide());
    }

    public void sendFullBadgeGuide(Player player) {
        beginSlowMessages(player);
        sendLines(player, isJapanese(player) ? japaneseBadgeGuide() : englishBadgeGuide());
    }

    public void sendMarketGuide(Player player) {
        beginSlowMessages(player);
        sendLines(player, isJapanese(player) ? japaneseMarketGuide() : englishMarketGuide());
    }

    public void sendShopGuide(Player player) {
        beginSlowMessages(player);
        sendLines(player, isJapanese(player) ? japaneseShopGuide() : englishShopGuide());
    }

    public void setHidden(Player player, boolean hidden) {
        PlayerProfile profile = playerProfileManager.getOrCreate(player);
        profile.setTutorialMessagesHidden(hidden);
    }

    public boolean isHidden(Player player) {
        return playerProfileManager
                .getOrCreate(player)
                .isTutorialMessagesHidden();
    }

    public boolean isJapanese(Player player) {
        String locale = player.getLocale();

        if (locale == null) {
            return false;
        }

        return locale.toLowerCase().startsWith("ja");
    }

    private void beginSlowMessages(Player player) {
        UUID playerId = player.getUniqueId();
        nextLineIndexes.put(playerId, 0);
        messageSessions.put(
                playerId,
                messageSessions.getOrDefault(playerId, 0) + 1
        );
    }

    private void sendLines(Player player, List<String> messages) {
        for (String message : messages) {
            sendLine(player, message);
        }
    }

    private void sendLine(Player player, String message) {
        UUID playerId = player.getUniqueId();
        int lineIndex = nextLineIndexes.getOrDefault(playerId, 0);
        int session = messageSessions.getOrDefault(playerId, 0);

        nextLineIndexes.put(playerId, lineIndex + 1);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) {
                return;
            }

            if (messageSessions.getOrDefault(playerId, 0) != session) {
                return;
            }

            player.sendMessage(message);
        }, lineIndex * LINE_DELAY_TICKS);
    }

    private List<String> japaneseJoinGuide() {
        return List.of(
                ChatColor.GOLD + "ようこそ、テリトリーワールドへ！",
                ChatColor.WHITE + "僕は君のガイドのテリーだよ。",
                ChatColor.GRAY + "このサーバーは普通のサバイバルに見えて、少しだけ違うんだ。",
                ChatColor.WHITE + "君は自分の土地を持って、ほかのプレイヤーから守ることができる。",
                ChatColor.YELLOW + "まずは /territory mode " + ChatColor.WHITE + "で土地の情報を見てみよう。",
                ChatColor.GRAY + "灰色の枠は、まだ誰も持っていない土地。",
                ChatColor.RED + "赤い枠は、ほかのプレイヤーの土地だよ。",
                ChatColor.WHITE + "土地を手に入れるには、そのチャンクに「戦力」を置く必要がある。",
                ChatColor.YELLOW + "戦力は /flag buy <value> " + ChatColor.WHITE + "で買えるよ。",
                ChatColor.GRAY + "<value> は置きたい戦力の数。1戦力 = 1goldだよ。",
                ChatColor.WHITE + "1gold = 1金の原石。片手に金の原石を持って /gold claim してみて！",
                ChatColor.GRAY + "右のsidebarに所持金が表示されるよ。",
                ChatColor.WHITE + "旗を買ったら、灰色の土地に置いてみよう。",
                ChatColor.AQUA + "旗が消えて枠が青くなったら、そのチャンクは君の土地だ。",
                ChatColor.WHITE + "ほかの人の土地を奪いたい？",
                ChatColor.YELLOW + "/flag buycontest " + ChatColor.WHITE + "で宣戦布告の旗を買えるよ。",
                ChatColor.WHITE + "相手の土地に置いて、制限時間まで旗を守り抜けば、その土地を奪える。",
                ChatColor.RED + "でも逆に、君の土地も狙われることがある。",
                ChatColor.WHITE + "大事な土地には戦力やバッジを置いて守っておこう。",
                ChatColor.GOLD + "もっと詳しく知りたいことはあるかな？",
                ChatColor.YELLOW + "/tutorial territory " + ChatColor.WHITE + "土地と旗について",
                ChatColor.YELLOW + "/tutorial team      " + ChatColor.WHITE + "仲間との協力について",
                ChatColor.YELLOW + "/tutorial badge     " + ChatColor.WHITE + "バッジと強化について",
                ChatColor.YELLOW + "/tutorial market    " + ChatColor.WHITE + "ほかのプレイヤーとの交易について",
                ChatColor.YELLOW + "/tutorial shop      " + ChatColor.WHITE + "ショップについて",
                ChatColor.YELLOW + "/tutorial           " + ChatColor.WHITE + "この話をもう一度聞く",
                ChatColor.YELLOW + "/tutorial off       " + ChatColor.WHITE + "この説明を表示しない",
                ChatColor.WHITE + "このサーバーでは" + ChatColor.AQUA + "Voice Chat" + ChatColor.WHITE + "がつかえます",
                ChatColor.WHITE + "インストールすることでほかのプレイヤーとVoiceChatで会話できます。"
        );
    }

    private List<String> englishJoinGuide() {
        return List.of(
                ChatColor.GOLD + "Welcome to Territory World!",
                ChatColor.WHITE + "I'm Terry, your guide.",
                ChatColor.GRAY + "This looks like normal survival, but there is a twist.",
                ChatColor.WHITE + "You can own land and protect it from other players.",
                ChatColor.YELLOW + "Start with /territory mode " + ChatColor.WHITE + "to see land information.",
                ChatColor.GRAY + "Gray borders are unclaimed land.",
                ChatColor.RED + "Red borders are land owned by another player.",
                ChatColor.WHITE + "To claim land, place power in that chunk.",
                ChatColor.YELLOW + "Buy power with /flag buy <value>" + ChatColor.WHITE + ".",
                ChatColor.GRAY + "<value> is the amount of power. 1 power = 1 gold.",
                ChatColor.YELLOW + "1 gold = 1 raw gold. Hold raw gold and use /gold claim.",
                ChatColor.GRAY + "Your balance appears on the right sidebar.",
                ChatColor.WHITE + "After buying a flag, place it in gray land.",
                ChatColor.AQUA + "If the flag disappears and the border turns blue, that chunk is yours.",
                ChatColor.WHITE + "Want to invade another player's land?",
                ChatColor.YELLOW + "/flag buycontest " + ChatColor.WHITE + "buys a declaration flag.",
                ChatColor.WHITE + "Place it on enemy land and defend it until time runs out to capture the land.",
                ChatColor.RED + "But your land can be invaded too.",
                ChatColor.WHITE + "Protect important land with power and badges.",
                ChatColor.GOLD + "Want to learn more?",
                ChatColor.YELLOW + "/tutorial territory " + ChatColor.WHITE + "land and flags",
                ChatColor.YELLOW + "/tutorial team      " + ChatColor.WHITE + "cooperation",
                ChatColor.YELLOW + "/tutorial badge     " + ChatColor.WHITE + "badges and buffs",
                ChatColor.YELLOW + "/tutorial market    " + ChatColor.WHITE + "player trading",
                ChatColor.YELLOW + "/tutorial shop      " + ChatColor.WHITE + "server shop",
                ChatColor.YELLOW + "/tutorial           " + ChatColor.WHITE + "hear this again",
                ChatColor.YELLOW + "/tutorial off       " + ChatColor.WHITE + "never show this again",
                ChatColor.WHITE + "This server supports " + ChatColor.AQUA + "Voice Chat" + ChatColor.WHITE + ".",
                ChatColor.WHITE + "Install the mod to talk with other players using voice chat."
        );
    }

    private List<String> japaneseTerritoryGuide() {
        return List.of(
                ChatColor.GOLD + "土地について説明するね。",
                ChatColor.WHITE + "この世界では、土地はチャンク単位で管理されているよ。",
                ChatColor.YELLOW + "/territory mode " + ChatColor.WHITE + "を使うと、周りの土地の状態を色で見られる。",
                ChatColor.GRAY + "灰色: まだ誰も持っていない土地",
                ChatColor.AQUA + "青色: 君がLandOwnerの土地",
                ChatColor.RED + "赤色: ほかのプレイヤーがLandOwnerの土地",
                ChatColor.YELLOW + "黄色: 侵略中の土地",
                ChatColor.WHITE + "土地を手に入れるには、戦力（旗）を置く必要がある。",
                ChatColor.YELLOW + "/flag buy <value> " + ChatColor.WHITE + "で旗を買って、未開拓のチャンクに置いてみよう。",
                ChatColor.GRAY + "<value> は旗の戦力。たとえば /flag buy 30 なら30戦力だよ。",
                ChatColor.WHITE + "最初にその土地を開拓したプレイヤーが LandOwner になる。",
                ChatColor.WHITE + "LandOwnerは土地の代表者で、アクセス権限を管理できる。",
                ChatColor.GRAY + "土地には誰でも戦力を置けるけど、建築やチェストなどは権限で管理されるよ。",
                ChatColor.YELLOW + "/territory access <type> <player> " + ChatColor.WHITE + "で権限を与えられる。",
                ChatColor.YELLOW + "/territory access chest <player> " + ChatColor.WHITE + "チェスト操作を許可",
                ChatColor.YELLOW + "/territory access place <player> " + ChatColor.WHITE + "ブロック設置を許可",
                ChatColor.YELLOW + "/territory access break <player> " + ChatColor.WHITE + "採掘速度低下を解除",
                ChatColor.YELLOW + "/territory access badge <player> " + ChatColor.WHITE + "土地バッジ操作を許可",
                ChatColor.YELLOW + "/territory access tnt <player> " + ChatColor.WHITE + "TNT破壊を許可",
                ChatColor.LIGHT_PURPLE + "バッジを土地につけると、そのチャンク内の対象プレイヤーに強化がかかるよ。",
                ChatColor.RED + "ほかのプレイヤーの土地が欲しくなった？",
                ChatColor.WHITE + "まず敵の土地に戦力を置いて、次にContest Flagを置くんだ。",
                ChatColor.YELLOW + "/flag buycontest " + ChatColor.WHITE + "でContest Flagを50goldで買えるよ。",
                ChatColor.WHITE + "攻撃側が制限時間まで守ればLandOwnerが変わる。",
                ChatColor.WHITE + "防衛側がContest Flagを壊せば防衛成功だよ。",
                ChatColor.GRAY + "制限時間は攻撃側の戦力と防衛側の戦力で自動計算される。",
                ChatColor.GOLD + "----- 土地コマンド -----",
                ChatColor.YELLOW + "/territory mode " + ChatColor.WHITE + "土地の色表示をオン/オフ",
                ChatColor.YELLOW + "/territory info " + ChatColor.WHITE + "今いる土地の情報を見る",
                ChatColor.YELLOW + "/territory badges " + ChatColor.WHITE + "土地バッジのインベントリを開く",
                ChatColor.YELLOW + "/territory transfer <player> " + ChatColor.WHITE + "LandOwnerを譲渡する",
                ChatColor.YELLOW + "/territory withdraw <value> " + ChatColor.WHITE + "土地から戦力を引き出して旗に戻す",
                ChatColor.YELLOW + "/territory unaccess <type> <player> " + ChatColor.WHITE + "指定アクセスを取り消す",
                ChatColor.YELLOW + "/territory accesslist " + ChatColor.WHITE + "アクセス許可一覧を見る"
        );
    }

    private List<String> englishTerritoryGuide() {
        return List.of(
                ChatColor.GOLD + "Let me explain land.",
                ChatColor.WHITE + "In this world, land is managed by chunks.",
                ChatColor.YELLOW + "/territory mode " + ChatColor.WHITE + "shows nearby land with colored borders.",
                ChatColor.GRAY + "Gray: unclaimed land",
                ChatColor.AQUA + "Blue: land where you are the LandOwner",
                ChatColor.RED + "Red: land owned by another player",
                ChatColor.YELLOW + "Yellow: land currently being contested",
                ChatColor.WHITE + "To claim land, place power with a Territory Flag.",
                ChatColor.YELLOW + "/flag buy <value> " + ChatColor.WHITE + "buys a flag.",
                ChatColor.WHITE + "The first player to open land becomes the LandOwner.",
                ChatColor.WHITE + "The LandOwner controls access permissions.",
                ChatColor.YELLOW + "/territory access <type> <player> " + ChatColor.WHITE + "grants access.",
                ChatColor.WHITE + "To invade land, place power first, then place a Contest Flag.",
                ChatColor.YELLOW + "/flag buycontest " + ChatColor.WHITE + "buys a Contest Flag for 50 gold.",
                ChatColor.GOLD + "----- Land Commands -----",
                ChatColor.YELLOW + "/territory mode " + ChatColor.WHITE + "toggle colored land display",
                ChatColor.YELLOW + "/territory info " + ChatColor.WHITE + "show current land info",
                ChatColor.YELLOW + "/territory badges " + ChatColor.WHITE + "open territory badge inventory",
                ChatColor.YELLOW + "/territory transfer <player> " + ChatColor.WHITE + "transfer LandOwner",
                ChatColor.YELLOW + "/territory withdraw <value> " + ChatColor.WHITE + "withdraw land power as a flag",
                ChatColor.YELLOW + "/territory unaccess <type> <player> " + ChatColor.WHITE + "revoke access",
                ChatColor.YELLOW + "/territory accesslist " + ChatColor.WHITE + "show access list"
        );
    }

    private List<String> japaneseTeamGuide() {
        return List.of(
                ChatColor.GOLD + "チームについて説明するね。",
                ChatColor.WHITE + "チームを使うと、ほかの土地所有者と協力関係になれるんだ。",
                ChatColor.GRAY + "土地の所有者はLandOwnerだけど、チームはLandOwner同士が協力するための仕組みだよ。",
                ChatColor.WHITE + "チームメンバーが君の土地に戦力を置いてくれると、敵がContest Flagを置いた時に防衛側として加算される。",
                ChatColor.AQUA + "仲間が多いほど土地を守りやすくなる。",
                ChatColor.RED + "でも、誰をチームに入れるかは大事。裏切られたら戦力が敵側になることもあるからね。",
                ChatColor.YELLOW + "もうひとつの利点はチームチャットだよ。",
                ChatColor.WHITE + "普通のチャットは50ブロック先までしか届かない。",
                ChatColor.YELLOW + "/teamchat <message> " + ChatColor.WHITE + "で近くのチームメンバーに話せる。",
                ChatColor.YELLOW + "/teamchat global <message> " + ChatColor.WHITE + "なら1goldでチーム全員に届くよ。",
                ChatColor.GOLD + "----- チームコマンド -----",
                ChatColor.YELLOW + "/team create <name> " + ChatColor.WHITE + "チームを作る",
                ChatColor.YELLOW + "/team invite <player> " + ChatColor.WHITE + "プレイヤーを招待する",
                ChatColor.YELLOW + "/team acceptinvite <team> " + ChatColor.WHITE + "招待を受ける",
                ChatColor.YELLOW + "/team join <team> " + ChatColor.WHITE + "参加申請を送る",
                ChatColor.YELLOW + "/team acceptjoin <player> " + ChatColor.WHITE + "参加申請を承認する",
                ChatColor.YELLOW + "/team kick <player> " + ChatColor.WHITE + "メンバーをキックする",
                ChatColor.YELLOW + "/team role <player> <role> " + ChatColor.WHITE + "役職を変更する",
                ChatColor.YELLOW + "/team info " + ChatColor.WHITE + "チーム情報を見る",
                ChatColor.YELLOW + "/team leave " + ChatColor.WHITE + "チームを抜ける"
        );
    }

    private List<String> englishTeamGuide() {
        return List.of(
                ChatColor.GOLD + "Let me explain teams.",
                ChatColor.WHITE + "Teams let you cooperate with other land owners.",
                ChatColor.GRAY + "Land is owned by LandOwners, but teams are how LandOwners work together.",
                ChatColor.WHITE + "When teammates place power in your land, it counts for defense during contests.",
                ChatColor.AQUA + "More trusted teammates means stronger defense.",
                ChatColor.RED + "Choose teammates carefully. Betrayal can change the war.",
                ChatColor.YELLOW + "/teamchat <message> " + ChatColor.WHITE + "talks to nearby teammates.",
                ChatColor.YELLOW + "/teamchat global <message> " + ChatColor.WHITE + "reaches your whole team for 1 gold.",
                ChatColor.GOLD + "----- Team Commands -----",
                ChatColor.YELLOW + "/team create <name> " + ChatColor.WHITE + "create a team",
                ChatColor.YELLOW + "/team invite <player> " + ChatColor.WHITE + "invite a player",
                ChatColor.YELLOW + "/team acceptinvite <team> " + ChatColor.WHITE + "accept an invite",
                ChatColor.YELLOW + "/team join <team> " + ChatColor.WHITE + "request to join a team",
                ChatColor.YELLOW + "/team acceptjoin <player> " + ChatColor.WHITE + "accept a join request",
                ChatColor.YELLOW + "/team kick <player> " + ChatColor.WHITE + "kick a member",
                ChatColor.YELLOW + "/team role <player> <role> " + ChatColor.WHITE + "change a role",
                ChatColor.YELLOW + "/team info " + ChatColor.WHITE + "show team info",
                ChatColor.YELLOW + "/team leave " + ChatColor.WHITE + "leave your team"
        );
    }

    private List<String> japaneseQuickBadgeGuide() {
        return List.of(
                ChatColor.LIGHT_PURPLE + "バッジを手に入れたよ！",
                ChatColor.YELLOW + "/badges " + ChatColor.WHITE + "で自分用バッジを装備できるよ。",
                ChatColor.YELLOW + "/territory badges " + ChatColor.WHITE + "で土地にバッジをつけられるよ。",
                ChatColor.GRAY + "この説明を消すなら /tutorial off"
        );
    }

    private List<String> englishQuickBadgeGuide() {
        return List.of(
                ChatColor.LIGHT_PURPLE + "You got a badge!",
                ChatColor.YELLOW + "/badges " + ChatColor.WHITE + "opens your player badge inventory.",
                ChatColor.YELLOW + "/territory badges " + ChatColor.WHITE + "equips badges on land.",
                ChatColor.GRAY + "Hide this guide with /tutorial off"
        );
    }

    private List<String> japaneseBadgeGuide() {
        return List.of(
                ChatColor.GOLD + "バッジについて説明するね。",
                ChatColor.WHITE + "バッジは、プレイヤーや土地を強化できる特別なアイテムだよ。",
                ChatColor.GRAY + "mobや作物から低確率でドロップして、効果は手に入れるまでわからないんだ。",
                ChatColor.WHITE + "攻撃力、移動速度、最大HP、ドロップ率、経験値などの効果があるよ。",
                ChatColor.YELLOW + "/badges " + ChatColor.WHITE + "で自分にバッジを装備できる。",
                ChatColor.YELLOW + "/territory badges " + ChatColor.WHITE + "で土地にバッジを装備できる。",
                ChatColor.LIGHT_PURPLE + "Target Badgeを土地に置くと、効果対象を team / other / me に絞れるよ。",
                ChatColor.RED + "バッジには期限がある。期限が来ると効果はなくなるよ。",
                ChatColor.RED + "倒されたり土地を取られたりすると、バッジを失うこともあるから気をつけて。",
                ChatColor.GREEN + "ショップやマーケットでもバッジを手に入れられるよ。",
                ChatColor.GOLD + "----- バッジコマンド -----",
                ChatColor.YELLOW + "/badges " + ChatColor.WHITE + "自分用バッジ装備を開く",
                ChatColor.YELLOW + "/territory badges " + ChatColor.WHITE + "土地バッジ装備を開く",
                ChatColor.YELLOW + "/territory info " + ChatColor.WHITE + "土地についているバッジを見る",
                ChatColor.YELLOW + "/shop " + ChatColor.WHITE + "ショップでバッジを買う",
                ChatColor.YELLOW + "/market " + ChatColor.WHITE + "マーケットでバッジを売買する"
        );
    }

    private List<String> englishBadgeGuide() {
        return List.of(
                ChatColor.GOLD + "Let me explain badges.",
                ChatColor.WHITE + "Badges are special items that strengthen players or land.",
                ChatColor.GRAY + "They rarely drop from mobs and crops, and their effects are unknown until you get them.",
                ChatColor.WHITE + "They can boost attack, speed, max HP, drops, experience, and more.",
                ChatColor.YELLOW + "/badges " + ChatColor.WHITE + "equips badges on yourself.",
                ChatColor.YELLOW + "/territory badges " + ChatColor.WHITE + "equips badges on land.",
                ChatColor.LIGHT_PURPLE + "Target Badges can limit land badge effects to team, other, or me.",
                ChatColor.RED + "Badges expire, and they may drop if you die or land is captured.",
                ChatColor.GREEN + "You can also get badges from the shop or market.",
                ChatColor.GOLD + "----- Badge Commands -----",
                ChatColor.YELLOW + "/badges " + ChatColor.WHITE + "open your player badge inventory",
                ChatColor.YELLOW + "/territory badges " + ChatColor.WHITE + "open territory badge inventory",
                ChatColor.YELLOW + "/territory info " + ChatColor.WHITE + "show badges equipped on this land",
                ChatColor.YELLOW + "/shop " + ChatColor.WHITE + "buy badges from the shop",
                ChatColor.YELLOW + "/market " + ChatColor.WHITE + "trade badges with players"
        );
    }

    private List<String> japaneseMarketGuide() {
        return List.of(
                ChatColor.GOLD + "マーケットについて説明するね。",
                ChatColor.YELLOW + "/market " + ChatColor.WHITE + "では、ほかのプレイヤーが出品したアイテムやバッジを買えるよ。",
                ChatColor.WHITE + "使わないアイテムやバッジを出品してお金を稼ごう。",
                ChatColor.GRAY + "売り上げから5%の利用料が焼却されるけど、離れていても取引できるのが便利だね。",
                ChatColor.YELLOW + "/market sell <price> " + ChatColor.WHITE + "で手に持っているアイテムを出品できる。",
                ChatColor.GRAY + "価格は小数でも設定できるよ。例: /market sell 12.345",
                ChatColor.WHITE + "Goldを使って取引するから、まずは金の原石を集めよう。",
                ChatColor.GOLD + "----- マーケット / Gold コマンド -----",
                ChatColor.YELLOW + "/market " + ChatColor.WHITE + "マーケットを開く",
                ChatColor.YELLOW + "/market sell <price> " + ChatColor.WHITE + "手に持ったアイテムを出品する",
                ChatColor.YELLOW + "/market search <keyword> " + ChatColor.WHITE + "商品を検索する",
                ChatColor.YELLOW + "/market mine " + ChatColor.WHITE + "自分の出品を見る",
                ChatColor.YELLOW + "/gold balance " + ChatColor.WHITE + "所持Goldを見る",
                ChatColor.YELLOW + "/gold claim " + ChatColor.WHITE + "片手の金の原石をbalanceに追加",
                ChatColor.YELLOW + "/gold deposit " + ChatColor.WHITE + "片手の金の原石をbalanceに追加",
                ChatColor.YELLOW + "/gold withdraw <amount> " + ChatColor.WHITE + "balanceから金の原石を引き出す",
                ChatColor.YELLOW + "/gold transfer <player> <amount> " + ChatColor.WHITE + "ほかのプレイヤーへGoldを送る"
        );
    }

    private List<String> englishMarketGuide() {
        return List.of(
                ChatColor.GOLD + "Let me explain the market.",
                ChatColor.YELLOW + "/market " + ChatColor.WHITE + "lets you buy items and badges listed by other players.",
                ChatColor.WHITE + "Sell items or badges you do not need and earn gold.",
                ChatColor.GRAY + "A 5% fee is burned from each sale.",
                ChatColor.YELLOW + "/market sell <price> " + ChatColor.WHITE + "lists the item in your hand.",
                ChatColor.GRAY + "Prices can use decimals. Example: /market sell 12.345",
                ChatColor.GOLD + "----- Market / Gold Commands -----",
                ChatColor.YELLOW + "/market " + ChatColor.WHITE + "open the market",
                ChatColor.YELLOW + "/market sell <price> " + ChatColor.WHITE + "list the held item",
                ChatColor.YELLOW + "/market search <keyword> " + ChatColor.WHITE + "search listings",
                ChatColor.YELLOW + "/market mine " + ChatColor.WHITE + "show your listings",
                ChatColor.YELLOW + "/gold balance " + ChatColor.WHITE + "show your gold balance",
                ChatColor.YELLOW + "/gold claim " + ChatColor.WHITE + "deposit held raw gold into balance",
                ChatColor.YELLOW + "/gold deposit " + ChatColor.WHITE + "deposit held raw gold into balance",
                ChatColor.YELLOW + "/gold withdraw <amount> " + ChatColor.WHITE + "withdraw raw gold from balance",
                ChatColor.YELLOW + "/gold transfer <player> <amount> " + ChatColor.WHITE + "send gold to another player"
        );
    }

    private List<String> japaneseShopGuide() {
        return List.of(
                ChatColor.GOLD + "ショップについて説明するね。",
                ChatColor.YELLOW + "/shop " + ChatColor.WHITE + "では、サーバーショップの商品を買えるよ。",
                ChatColor.WHITE + "ショップには常時商品と限定商品がある。",
                ChatColor.GRAY + "常時商品はいつでも買える。攻撃、最大HP、移動速度、経験値、TargetなどのCommonバッジが並ぶよ。",
                ChatColor.WHITE + "限定商品は2時間ごとに入れ替わる。",
                ChatColor.GRAY + "Mobや作物を対象にした、少しレアなバッジが販売されることがある。",
                ChatColor.RED + "高レアのバッジは高いけど、在庫も少ないから見つけたら早めに買おう。",
                ChatColor.GOLD + "----- ショップコマンド -----",
                ChatColor.YELLOW + "/shop " + ChatColor.WHITE + "ショップを開く",
                ChatColor.YELLOW + "/gold balance " + ChatColor.WHITE + "買い物前に所持Goldを見る",
                ChatColor.YELLOW + "/gold claim " + ChatColor.WHITE + "金の原石をGoldにする",
                ChatColor.YELLOW + "/market " + ChatColor.WHITE + "Goldを稼ぐために取引する"
        );
    }

    private List<String> englishShopGuide() {
        return List.of(
                ChatColor.GOLD + "Let me explain the shop.",
                ChatColor.YELLOW + "/shop " + ChatColor.WHITE + "lets you buy server shop items.",
                ChatColor.WHITE + "There are always-available items and limited items.",
                ChatColor.GRAY + "Always-available items include Common badges for attack, max HP, speed, experience, Target, and more.",
                ChatColor.WHITE + "Limited items rotate every 2 hours.",
                ChatColor.GRAY + "Rare mob or crop badges may appear there.",
                ChatColor.RED + "High-rarity badges are expensive and have low stock.",
                ChatColor.GOLD + "----- Shop Commands -----",
                ChatColor.YELLOW + "/shop " + ChatColor.WHITE + "open the shop",
                ChatColor.YELLOW + "/gold balance " + ChatColor.WHITE + "check gold before buying",
                ChatColor.YELLOW + "/gold claim " + ChatColor.WHITE + "turn raw gold into balance",
                ChatColor.YELLOW + "/market " + ChatColor.WHITE + "trade with players to earn gold"
        );
    }
}
