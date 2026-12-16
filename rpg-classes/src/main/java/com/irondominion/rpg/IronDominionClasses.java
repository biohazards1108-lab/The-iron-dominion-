package com.irondominion.rpg;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.Material;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public final class IronDominionClasses extends JavaPlugin implements Listener, TabExecutor {
    private final Map<String, ClassDef> catalog = new LinkedHashMap<>();
    private final Map<UUID, Profile> profiles = new HashMap<>();
    private final Map<Integer, UUID> saintSeats = new TreeMap<>();
    private File playerFile, saintFile;
    private YamlConfiguration playerData, saintData;
    private NamespacedKey soulBookKey;

    private static final String[] ARCHETYPES = {"Vanguard","Arcanist","Ranger","Warden","Duelist","Invoker","Reaper","Templar","Artificer","Mystic"};
    private static final String[] DISCIPLINES = {"of the Ember","of the Frost","of the Storm","of the Void","of the Dawn","of the Abyss","of the Wild","of the Iron","of the Arcane","of the Eclipse"};
    private static final String[] DESCRIPTIONS = {
        "A front-line combatant who turns pressure into momentum.",
        "A scholar of volatile forces and disciplined spellcraft.",
        "A mobile hunter who controls distance and chooses the battlefield.",
        "A steadfast protector who survives where others fall.",
        "A precise fighter built around timing, counters, and lethal openings.",
        "A channeler who shapes supernatural power into focused attacks.",
        "A relentless executioner who grows stronger in prolonged combat.",
        "A sworn guardian whose conviction hardens body and spirit.",
        "A maker of devices, traps, and tactical advantages.",
        "A rare talent who bends the hidden laws beneath the world."
    };
    private static final String[] STAT_NAMES = {"might","agility","vitality","intellect","spirit"};

    @Override public void onEnable() {
        soulBookKey = new NamespacedKey(this, "soul_book");
        buildCatalog();
        loadData();
        Bukkit.getPluginManager().registerEvents(this, this);
        Objects.requireNonNull(getCommand("class")).setExecutor(this);
        Objects.requireNonNull(getCommand("class")).setTabCompleter(this);
        Objects.requireNonNull(getCommand("soulbook")).setExecutor(this);
        getLogger().info("Loaded " + catalog.size() + " disciplines and " + saintSeats.size() + "/5 Saint seats.");
    }

    @Override public void onDisable() { saveData(); }

    private void buildCatalog() {
        for (int a=0; a<ARCHETYPES.length; a++) for (int d=0; d<DISCIPLINES.length; d++) {
            String id = (ARCHETYPES[a] + "_" + DISCIPLINES[d]).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","_");
            String name = ARCHETYPES[a] + " " + DISCIPLINES[d];
            double[] b = archetypeBonus(a);
            catalog.put(id, new ClassDef(id,name,ARCHETYPES[a],DISCIPLINES[d],DESCRIPTIONS[a],
                b[0]+(d%3)*0.15,b[1]+((d+1)%3)*0.15,b[2]+((d+2)%3)*0.15,b[3]+(d%2)*0.2,b[4]+((d+1)%2)*0.2));
        }
    }

    private double[] archetypeBonus(int a) {
        return switch(a) {
            case 0 -> new double[]{2.2,0.5,1.8,0.1,0.5};
            case 1 -> new double[]{0.2,0.5,0.4,2.4,1.8};
            case 2 -> new double[]{0.8,2.3,0.8,0.7,0.6};
            case 3 -> new double[]{1.0,0.3,2.4,0.4,1.4};
            case 4 -> new double[]{1.8,2.0,0.7,0.4,0.6};
            case 5 -> new double[]{0.4,0.6,0.7,1.8,2.0};
            case 6 -> new double[]{2.0,1.2,1.3,0.4,0.7};
            case 7 -> new double[]{1.0,0.3,2.0,0.5,1.8};
            case 8 -> new double[]{0.8,0.8,0.8,2.0,1.2};
            default -> new double[]{0.5,1.0,0.8,1.5,2.0};
        };
    }

    private void loadData() {
        if (!getDataFolder().exists()) getDataFolder().mkdirs();
        playerFile = new File(getDataFolder(),"players.yml");
        saintFile = new File(getDataFolder(),"saints.yml");
        playerData = YamlConfiguration.loadConfiguration(playerFile);
        saintData = YamlConfiguration.loadConfiguration(saintFile);
        ConfigurationSection seats=saintData.getConfigurationSection("seats");
        if(seats!=null) for (String key : seats.getKeys(false)) {
            try { int seat=Integer.parseInt(key); UUID id=UUID.fromString(seats.getString(key)); if(seat>=1&&seat<=5) saintSeats.put(seat,id); }
            catch(Exception ignored) { getLogger().warning("Ignoring invalid Saint seat entry: "+key); }
        }
        ConfigurationSection root=playerData.getConfigurationSection("players");
        if(root!=null) for(String key:root.getKeys(false)) {
            try {
                UUID id=UUID.fromString(key); String p="players."+key;
                Profile profile=new Profile();
                profile.mainClass=playerData.getString(p+".main","");
                profile.subClass=playerData.getString(p+".sub","");
                profile.xp=playerData.getInt(p+".xp",0);
                profile.rank=Rank.from(playerData.getString(p+".rank","BEGINNER"));
                profile.stats=new Stats(playerData.getInt(p+".stats.might",5),playerData.getInt(p+".stats.agility",5),
                    playerData.getInt(p+".stats.vitality",5),playerData.getInt(p+".stats.intellect",5),playerData.getInt(p+".stats.spirit",5));
                profile.rolled=playerData.getBoolean(p+".rolled",false);
                profiles.put(id,profile);
            } catch(Exception ignored) {}
        }
    }

    private void saveData() {
        if(playerData==null) return;
        playerData.set("players",null);
        for(Map.Entry<UUID,Profile> e:profiles.entrySet()) {
            String p="players."+e.getKey(); Profile v=e.getValue();
            playerData.set(p+".main",v.mainClass); playerData.set(p+".sub",v.subClass);
            playerData.set(p+".xp",v.xp); playerData.set(p+".rank",v.rank.name()); playerData.set(p+".rolled",v.rolled);
            playerData.set(p+".stats.might",v.stats.might); playerData.set(p+".stats.agility",v.stats.agility);
            playerData.set(p+".stats.vitality",v.stats.vitality); playerData.set(p+".stats.intellect",v.stats.intellect); playerData.set(p+".stats.spirit",v.stats.spirit);
        }
        saintData.set("seats",null);
        for(Map.Entry<Integer,UUID> e:saintSeats.entrySet()) saintData.set("seats."+e.getKey(),e.getValue().toString());
        try { playerData.save(playerFile); saintData.save(saintFile); }
        catch(IOException ex) { getLogger().severe("Could not persist class data: "+ex.getMessage()); }
    }

    @EventHandler public void onJoin(PlayerJoinEvent e) {
        Profile p=profiles.computeIfAbsent(e.getPlayer().getUniqueId(),id->new Profile());
        if(!p.rolled) { p.stats=Stats.roll(); p.rolled=true; }
        Bukkit.getScheduler().runTask(this,()->applyBonuses(e.getPlayer(),p));
    }
    @EventHandler public void onQuit(PlayerQuitEvent e) { saveData(); }
    @EventHandler public void onMobDefeat(EntityDeathEvent e) {
        Player killer=e.getEntity().getKiller();
        if(killer==null) return;
        Profile p=profile(killer);
        if(p.mainClass.isBlank() || p.rank.ordinal()>=Rank.GRANDMASTER.ordinal()) return;
        int min=getConfig().getInt("progression.mob-kill-xp-min",5);
        int max=getConfig().getInt("progression.mob-kill-xp-max",40);
        int award=Math.max(1,Math.min(max,Math.max(min,e.getDroppedExp()+10)));
        p.xp+=award;
        while(p.rank.ordinal()<Rank.GRANDMASTER.ordinal() && p.xp>=p.rank.nextXp) {
            p.rank=p.rank.next();
            message(killer,"Your discipline advances: "+p.rank.label+".");
        }
        saveData();
    }
    @EventHandler public void onDamage(EntityDamageByEntityEvent e) {
        if(e.getDamager() instanceof Player player) {
            Profile p=profiles.get(player.getUniqueId());
            if(p!=null && !p.mainClass.isBlank()) {
                ClassDef d=catalog.get(p.mainClass);
                if(d!=null) e.setDamage(e.getDamage()*(1.0+Math.min(0.30,(p.stats.might+d.mightBonus)*0.004)));
            }
        }
    }

    private void applyBonuses(Player player, Profile p) {
        player.getActivePotionEffects().stream().filter(x->x.getDuration()>1000000).forEach(x->player.removePotionEffect(x.getType()));
        if(p.mainClass.isBlank()) return;
        ClassDef d=catalog.get(p.mainClass); if(d==null) return;
        int tier=p.rank.ordinal();
        if(d.agilityBonus+p.stats.agility>15) player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,20*60*60,Math.min(1,tier/2),true,false));
        if(d.vitalityBonus+p.stats.vitality>17) player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,20*60*60,0,true,false));
        if(d.intellectBonus+p.stats.intellect>17) player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE,20*60*60,0,true,false));
        if(d.spiritBonus+p.stats.spirit>18) player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION,20*60*60,0,true,false));
    }

    private Profile profile(Player p) { return profiles.computeIfAbsent(p.getUniqueId(),id->{Profile x=new Profile(); x.stats=Stats.roll(); x.rolled=true; return x;}); }
    private void message(CommandSender s,String m) { s.sendMessage(ChatColor.DARK_PURPLE+"[IRON DOMINION] "+ChatColor.LIGHT_PURPLE+m); }
    private String pretty(String id) { ClassDef d=catalog.get(id); return d==null?"Unchosen":d.name; }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(command.getName().equalsIgnoreCase("soulbook")) {
            if(!(sender instanceof Player p)) { message(sender,"Only players may open the Soul Book."); return true; }
            ItemStack book=new ItemStack(Material.WRITTEN_BOOK); ItemMeta meta=book.getItemMeta();
            meta.setDisplayName(ChatColor.DARK_PURPLE+"Soul Book"); meta.setLore(List.of(ChatColor.GRAY+"The Dominion's record of your soul.",ChatColor.LIGHT_PURPLE+"Use /class to shape your path."));
            meta.getPersistentDataContainer().set(soulBookKey,PersistentDataType.BYTE,(byte)1); book.setItemMeta(meta);
            p.getInventory().addItem(book); message(p,"Your Soul Book has been placed in your inventory."); return true;
        }
        if(args.length==0 || args[0].equalsIgnoreCase("help")) {
            message(sender,"/class list | choose <id> | sub <id> | stats | saint | progress"); return true;
        }
        if(args[0].equalsIgnoreCase("list")) {
            int page=args.length>1?Math.max(1,parseInt(args[1],1)):1;
            List<ClassDef> all=new ArrayList<>(catalog.values()); int from=(page-1)*10;
            message(sender,"Disciplines — page "+page+"/10");
            for(int i=from;i<Math.min(from+10,all.size());i++) message(sender,all.get(i).id+" — "+all.get(i).name);
            return true;
        }
        if(!(sender instanceof Player player)) { message(sender,"This action requires a player."); return true; }
        Profile p=profile(player);
        if(args[0].equalsIgnoreCase("choose") || args[0].equalsIgnoreCase("sub")) {
            if(args.length<2) { message(player,"Provide a class ID from /class list."); return true; }
            String id=String.join("_",Arrays.copyOfRange(args,1,args.length)).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","_");
            if(!catalog.containsKey(id)) { message(player,"Unknown discipline. Use /class list."); return true; }
            if(args[0].equalsIgnoreCase("choose")) {
                if(!p.mainClass.isBlank() && !player.hasPermission("irondominion.classes.change")) { message(player,"Your main class is bound. Ask an admin to grant irondominion.classes.change."); return true; }
                p.mainClass=id; p.rank=Rank.BEGINNER; p.xp=0;
                message(player,"Main class bound: "+pretty(id));
            } else { p.subClass=id; message(player,"Sub-discipline bound: "+pretty(id)); }
            applyBonuses(player,p); saveData(); return true;
        }
        if(args[0].equalsIgnoreCase("stats")) {
            Stats s=p.stats; message(player,"Main: "+pretty(p.mainClass)+" | Sub: "+pretty(p.subClass));
            message(player,"Rank: "+p.rank.label+" | Class XP: "+p.xp+"/"+p.rank.nextXp);
            message(player,"Might "+s.might+" • Agility "+s.agility+" • Vitality "+s.vitality+" • Intellect "+s.intellect+" • Spirit "+s.spirit); return true;
        }
        if(args[0].equalsIgnoreCase("progress")) { message(player,"Class XP is earned from combat. Next rank: "+p.rank.next().label+" at "+p.rank.nextXp+" XP."); return true; }
        if(args[0].equalsIgnoreCase("saint")) {
            if(p.rank!=Rank.GRANDMASTER) { message(player,"Only a Grandmaster may petition for one of the Five Saint seats."); return true; }
            synchronized(saintSeats) {
                for(UUID id:saintSeats.values()) if(id.equals(player.getUniqueId())) { message(player,"You already hold a Saint seat."); return true; }
                for(int seat=1;seat<=5;seat++) if(!saintSeats.containsKey(seat)) {
                    saintSeats.put(seat,player.getUniqueId()); p.rank=Rank.SAINT; saveData(); message(player,"Seat "+seat+" has recognized your name. You are now one of the Five Saints."); return true;
                }
            }
            message(player,"All Five Saint seats are occupied. The Sixth remains unspoken."); return true;
        }
        message(player,"Unknown action. /class help"); return true;
    }

    @Override public List<String> onTabComplete(CommandSender s,Command c,String a,String[] args) {
        if(args.length==1) return Arrays.asList("help","list","choose","sub","stats","progress","saint");
        if(args.length>=2 && (args[0].equalsIgnoreCase("choose")||args[0].equalsIgnoreCase("sub"))) return catalog.keySet().stream().filter(x->x.startsWith(args[1].toLowerCase(Locale.ROOT))).limit(30).toList();
        return Collections.emptyList();
    }
    private int parseInt(String s,int fallback) { try{return Integer.parseInt(s);}catch(Exception e){return fallback;} }

    private enum Rank {
        BEGINNER("Beginner",0,100), APPRENTICE("Apprentice",100,300), MASTER("Master",300,700), GRANDMASTER("Grandmaster",700,1500), SAINT("Saint",1500,Integer.MAX_VALUE);
        final String label; final int minXp,nextXp;
        Rank(String l,int min,int next){label=l;minXp=min;nextXp=next;}
        Rank next(){return values()[Math.min(ordinal()+1,values().length-1)];}
        static Rank from(String s){try{return valueOf(s);}catch(Exception e){return BEGINNER;}}
    }
    private static final class ClassDef {
        final String id,name,archetype,aspect,description; final double mightBonus,agilityBonus,vitalityBonus,intellectBonus,spiritBonus;
        ClassDef(String id,String n,String a,String aspect,String desc,double m,double ag,double v,double i,double s){this.id=id;name=n;archetype=a;this.aspect=aspect;description=desc;mightBonus=m;agilityBonus=ag;vitalityBonus=v;intellectBonus=i;spiritBonus=s;}
    }
    private static final class Stats {
        int might,agility,vitality,intellect,spirit;
        Stats(int m,int a,int v,int i,int s){might=m;agility=a;vitality=v;intellect=i;spirit=s;}
        static Stats roll(){ThreadLocalRandom r=ThreadLocalRandom.current();return new Stats(r.nextInt(5,11),r.nextInt(5,11),r.nextInt(5,11),r.nextInt(5,11),r.nextInt(5,11));}
    }
    private static final class Profile {
        String mainClass="",subClass=""; int xp=0; Rank rank=Rank.BEGINNER; boolean rolled=false; Stats stats=Stats.roll();
    }
}
