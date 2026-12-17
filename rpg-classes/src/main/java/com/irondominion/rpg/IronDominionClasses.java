package com.irondominion.rpg;

import com.google.gson.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public final class IronDominionClasses extends JavaPlugin implements Listener, TabExecutor {
    private final Map<String,ClassDef> catalog=new LinkedHashMap<>();
    private final Map<String,Integer> classModelIds=new HashMap<>();
    private final Map<UUID,Profile> profiles=new HashMap<>();
    private final Map<Integer,UUID> saintSeats=new TreeMap<>();
    private File playerFile,saintFile; private YamlConfiguration playerData,saintData;
    private NamespacedKey soulBookKey,menuKey;
    private static final int PAGE_SIZE=28;
    private static final String PREFIX=ChatColor.DARK_PURPLE+"[IRON DOMINION] "+ChatColor.LIGHT_PURPLE;

    @Override public void onEnable(){
        soulBookKey=new NamespacedKey(this,"soul_book"); menuKey=new NamespacedKey(this,"soul_menu_action");
        saveDefaultConfig(); loadCatalog(); loadData(); Bukkit.getPluginManager().registerEvents(this,this);
        Objects.requireNonNull(getCommand("class")).setExecutor(this); Objects.requireNonNull(getCommand("class")).setTabCompleter(this);
        Objects.requireNonNull(getCommand("soulbook")).setExecutor(this);
        getLogger().info("Loaded "+catalog.size()+" lore-backed disciplines; "+saintSeats.size()+"/5 Saint seats occupied.");
        Bukkit.getScheduler().runTaskTimer(this,()->{for(Player p:Bukkit.getOnlinePlayers()){Profile v=profiles.get(p.getUniqueId());if(v!=null)applyBonuses(p,v);}},200L,200L);
    }
    @Override public void onDisable(){saveData();}
    private void loadCatalog(){
        try(InputStream in=getResource("class-codex.json")){
            if(in==null) throw new IllegalStateException("class-codex.json missing from plugin jar");
            JsonObject root=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
            JsonArray entries=root.getAsJsonArray("entries");
            for(JsonElement el:entries){JsonObject o=el.getAsJsonObject(); ClassDef d=new ClassDef(
                str(o,"id"),str(o,"name"),str(o,"archetype"),str(o,"aspect"),str(o,"originLore"),
                str(o,"temperament"),str(o,"combatIdentity"),str(o,"benefits"),str(o,"drawbacks"),
                str(o,"signatureAbility"),str(o,"partyRole"),str(o,"roleplayGuidance"),readRanks(o.getAsJsonObject("rankEvolution")));
                catalog.put(d.id,d);classModelIds.put(d.id,13000+catalog.size());
            }
            if(catalog.size()!=100) throw new IllegalStateException("Expected exactly 100 disciplines; found "+catalog.size());
        }catch(Exception ex){throw new IllegalStateException("Could not load the 100-class lore codex",ex);}
    }
    private String str(JsonObject o,String k){return o.has(k)&&!o.get(k).isJsonNull()?o.get(k).getAsString():"";}
    private Map<String,String> readRanks(JsonObject o){Map<String,String> m=new LinkedHashMap<>(); for(String k:List.of("beginner","apprentice","master","grandmaster","saint"))m.put(k,str(o,k));return m;}
    private void loadData(){
        getDataFolder().mkdirs(); playerFile=new File(getDataFolder(),"players.yml"); saintFile=new File(getDataFolder(),"saints.yml");
        playerData=YamlConfiguration.loadConfiguration(playerFile); saintData=YamlConfiguration.loadConfiguration(saintFile);
        var seats=saintData.getConfigurationSection("seats"); if(seats!=null)for(String k:seats.getKeys(false))try{int n=Integer.parseInt(k);UUID id=UUID.fromString(seats.getString(k));if(n>0&&n<=5)saintSeats.put(n,id);}catch(Exception ex){getLogger().warning("Ignoring invalid Saint seat "+k);}
        var root=playerData.getConfigurationSection("players");if(root!=null)for(String k:root.getKeys(false))try{
            UUID id=UUID.fromString(k);String p="players."+k;Profile v=new Profile();v.main=playerData.getString(p+".main","");v.sub=playerData.getString(p+".sub","");v.xp=playerData.getInt(p+".xp");v.rank=Rank.valueOf(playerData.getString(p+".rank","BEGINNER"));v.rolled=playerData.getBoolean(p+".rolled",false);
            v.stats=new Stats(playerData.getInt(p+".stats.might",5),playerData.getInt(p+".stats.agility",5),playerData.getInt(p+".stats.vitality",5),playerData.getInt(p+".stats.intellect",5),playerData.getInt(p+".stats.spirit",5));profiles.put(id,v);
        }catch(Exception ex){getLogger().warning("Skipped invalid player profile "+k);}
    }
    private void saveData(){
        if(playerData==null)return;playerData.set("players",null);
        for(var e:profiles.entrySet()){String p="players."+e.getKey();Profile v=e.getValue();playerData.set(p+".main",v.main);playerData.set(p+".sub",v.sub);playerData.set(p+".xp",v.xp);playerData.set(p+".rank",v.rank.name());playerData.set(p+".rolled",v.rolled);playerData.set(p+".stats.might",v.stats.might);playerData.set(p+".stats.agility",v.stats.agility);playerData.set(p+".stats.vitality",v.stats.vitality);playerData.set(p+".stats.intellect",v.stats.intellect);playerData.set(p+".stats.spirit",v.stats.spirit);}
        saintData.set("seats",null);for(var e:saintSeats.entrySet())saintData.set("seats."+e.getKey(),e.getValue().toString());
        try{playerData.save(playerFile);saintData.save(saintFile);}catch(IOException ex){getLogger().severe("Save failed: "+ex.getMessage());}
    }
    private Profile profile(Player p){Profile v=profiles.computeIfAbsent(p.getUniqueId(),id->new Profile());if(!v.rolled){v.stats=Stats.roll();v.rolled=true;}return v;}
    @EventHandler public void join(PlayerJoinEvent e){Profile p=profile(e.getPlayer());giveSoulBook(e.getPlayer());applyBonuses(e.getPlayer(),p);}
    @EventHandler public void quit(PlayerQuitEvent e){saveData();}
    @EventHandler public void mobKill(EntityDeathEvent e){Player killer=e.getEntity().getKiller();if(killer==null)return;Profile p=profile(killer);if(p.main.isBlank()||p.rank.ordinal()>=Rank.GRANDMASTER.ordinal())return;int xp=Math.max(1,Math.min(getConfig().getInt("progression.mob-kill-xp-max",40),Math.max(getConfig().getInt("progression.mob-kill-xp-min",5),e.getDroppedExp()+10)));p.xp+=xp;while(p.rank.ordinal()<Rank.GRANDMASTER.ordinal()&&p.xp>=p.rank.nextAt){p.rank=p.rank.next();tell(killer,"Your discipline advances to "+p.rank.label+".");}saveData();}
    @EventHandler public void damage(EntityDamageByEntityEvent e){if(e.getDamager() instanceof Player p){Profile v=profiles.get(p.getUniqueId());if(v!=null&&!v.main.isBlank()){ClassDef d=catalog.get(v.main);if(d!=null)e.setDamage(e.getDamage()*(1+Math.min(.30,(v.stats.might+affinity(d,"Might"))*.004)));}}}
    private double affinity(ClassDef d,String stat){return switch(d.archetype){case "Vanguard","Duelist","Reaper"->stat.equals("Might")?2:0;case "Arcanist","Invoker","Mystic","Artificer"->stat.equals("Intellect")?2:0;case "Ranger"->stat.equals("Agility")?2:0;case "Warden","Templar"->stat.equals("Vitality")?2:0;default->0;};}
    private void applyBonuses(Player p,Profile v){if(v.main.isBlank())return;ClassDef d=catalog.get(v.main);if(d==null)return;
        refreshEffect(p,org.bukkit.potion.PotionEffectType.SPEED,v.stats.agility+affinity(d,"Agility")>=17);
        refreshEffect(p,org.bukkit.potion.PotionEffectType.RESISTANCE,v.stats.vitality+affinity(d,"Vitality")>=18);
        refreshEffect(p,org.bukkit.potion.PotionEffectType.HASTE,v.stats.intellect+affinity(d,"Intellect")>=18);
        refreshEffect(p,org.bukkit.potion.PotionEffectType.REGENERATION,v.stats.spirit>=19);
    }
    private void refreshEffect(Player p,org.bukkit.potion.PotionEffectType type,boolean earned){if(!earned)return;org.bukkit.potion.PotionEffect current=p.getPotionEffect(type);if(current==null||current.getDuration()<240){if(current==null||current.getAmplifier()<=0)p.addPotionEffect(new org.bukkit.potion.PotionEffect(type,20*30,0,true,false,false));}}
    private void tell(CommandSender s,String m){s.sendMessage(PREFIX+m);}
    private void giveSoulBook(Player p){for(ItemStack it:p.getInventory().getContents())if(isSoulBook(it))return;ItemStack book=new ItemStack(Material.WRITTEN_BOOK);ItemMeta meta=book.getItemMeta();meta.setDisplayName(ChatColor.DARK_PURPLE+"Soul Book");meta.setCustomModelData(12002);meta.setLore(List.of(ChatColor.GRAY+"The living codex of your discipline.",ChatColor.LIGHT_PURPLE+"Tap to open • Touch friendly"));meta.getPersistentDataContainer().set(soulBookKey,PersistentDataType.BYTE,(byte)1);book.setItemMeta(meta);Map<Integer,ItemStack> overflow=p.getInventory().addItem(book);for(ItemStack drop:overflow.values())p.getWorld().dropItemNaturally(p.getLocation(),drop);}
    private boolean isSoulBook(ItemStack it){return it!=null&&it.hasItemMeta()&&it.getItemMeta().getPersistentDataContainer().has(soulBookKey,PersistentDataType.BYTE);}
    private ItemStack item(Material mat,String name,List<String> lore,String action){
        ItemStack it=new ItemStack(mat);ItemMeta im=it.getItemMeta();im.setDisplayName(ChatColor.LIGHT_PURPLE+name);im.setLore(lore.stream().map(x->ChatColor.GRAY+x).toList());if(action!=null)im.getPersistentDataContainer().set(menuKey,PersistentDataType.STRING,action);it.setItemMeta(im);return it;
    }
    private Inventory menu(String title,String type,int page,String id){MenuHolder h=new MenuHolder(type,page,id);Inventory inv=Bukkit.createInventory(h,54,ChatColor.DARK_PURPLE+title);h.inventory=inv;return inv;}
    private void openList(Player p,int page){
        List<ClassDef> all=new ArrayList<>(catalog.values());int pages=(all.size()+PAGE_SIZE-1)/PAGE_SIZE;page=Math.max(0,Math.min(page,pages-1));Inventory inv=menu("Soul Book • Disciplines","list",page,"");
        for(int i=0;i<PAGE_SIZE;i++){int n=page*PAGE_SIZE+i;if(n>=all.size())break;ClassDef d=all.get(n);inv.setItem(i,classIcon(d));}
        inv.setItem(45,item(Material.ARROW,"Previous page",List.of("Browse earlier disciplines."),"page:"+(page-1)));
        inv.setItem(49,item(Material.NETHER_STAR,"Your Soul",List.of("Main: "+name(profile(p).main),"Sub: "+name(profile(p).sub),"Rank: "+profile(p).rank.label,"Tap to view your stats."),"stats"));
        inv.setItem(53,item(Material.ARROW,"Next page",List.of("Browse more disciplines."),"page:"+(page+1)));
        inv.setItem(48,item(Material.BOOK,"How to choose",List.of("Tap a discipline to inspect its lore.","Choose it as your main or sub-class.","Your first main-class choice is permanent unless an admin grants change permission."),"noop"));
        p.openInventory(inv);
    }
    private ItemStack classIcon(ClassDef d){ItemStack icon=item(Material.WRITTEN_BOOK,d.name,List.of(d.archetype+" • "+d.aspect,"Role: "+d.partyRole,"Aspect: "+d.aspect,"Unique discipline crest • Tap to inspect."),"detail:"+d.id);ItemMeta meta=icon.getItemMeta();meta.setCustomModelData(classModelIds.getOrDefault(d.id,13001));icon.setItemMeta(meta);return icon;}
    private String name(String id){ClassDef d=catalog.get(id);return d==null?"Unchosen":d.name;}
    private void openDetail(Player p,String id){
        ClassDef d=catalog.get(id);if(d==null)return;Inventory inv=menu("Soul Codex • "+d.name,"detail",0,id);
        inv.setItem(4,item(Material.ENCHANTED_BOOK,d.name,List.of("Archetype: "+d.archetype,"Aspect: "+d.aspect,"Party role: "+d.partyRole,"Signature: "+d.signatureAbility),"noop"));
        inv.setItem(10,item(Material.PAPER,"Origin & history",wrap(d.originLore),"noop"));
        inv.setItem(12,item(Material.PLAYER_HEAD,"Temperament & conduct",wrap(d.temperament+" "+d.roleplayGuidance),"noop"));
        inv.setItem(14,item(Material.IRON_SWORD,"Combat identity",wrap(d.combatIdentity),"noop"));
        inv.setItem(16,item(Material.EMERALD,"Benefits & strengths",wrap(d.benefits),"noop"));
        inv.setItem(28,item(Material.BARRIER,"Drawbacks & weaknesses",wrap(d.drawbacks),"noop"));
        inv.setItem(30,item(Material.NETHER_STAR,"Signature ability",wrap(d.signatureAbility),"noop"));
        inv.setItem(32,item(Material.BOOK,"Rank evolution",rankLore(d),"noop"));
        inv.setItem(45,item(Material.ARROW,"Back to disciplines",List.of("Return to the class index."),"back"));
        inv.setItem(48,item(Material.LIME_DYE,"Choose as main class",List.of("Bind this as your primary discipline."),"main:"+id));
        inv.setItem(50,item(Material.CYAN_DYE,"Choose as sub-class",List.of("Bind this as your secondary discipline."),"sub:"+id));
        p.openInventory(inv);
    }
    private List<String> wrap(String s){List<String> out=new ArrayList<>();for(String part:s.split("(?<=[.!?])\\s+")){String line=part;while(line.length()>48){int cut=line.lastIndexOf(' ',48);if(cut<15)cut=48;out.add(line.substring(0,cut));line=line.substring(cut).strip();}if(!line.isBlank())out.add(line);}return out;}
    private List<String> rankLore(ClassDef d){List<String> l=new ArrayList<>();for(String r:List.of("beginner","apprentice","master","grandmaster","saint")){l.add(r.substring(0,1).toUpperCase()+r.substring(1)+":");l.addAll(wrap(d.ranks.getOrDefault(r,"")));}return l;}
    private void openStats(Player p){Profile v=profile(p);Inventory inv=menu("Soul Book • Your Soul","stats",0,"");inv.setItem(13,item(Material.PLAYER_HEAD,"Soul Attributes",List.of("Main: "+name(v.main),"Sub: "+name(v.sub),"Rank: "+v.rank.label,"Class XP: "+v.xp+" / "+v.rank.nextAt,"Might: "+v.stats.might,"Agility: "+v.stats.agility,"Vitality: "+v.stats.vitality,"Intellect: "+v.stats.intellect,"Spirit: "+v.stats.spirit),"noop"));inv.setItem(49,item(Material.ARROW,"Back to disciplines",List.of("Return to the codex."),"back"));p.openInventory(inv);}
    private List<String> lore(String s){return List.of(s);}
    @EventHandler public void interact(PlayerInteractEvent e){ItemStack it=e.getItem();if(it==null||!it.hasItemMeta()||!it.getItemMeta().getPersistentDataContainer().has(soulBookKey,PersistentDataType.BYTE))return;e.setCancelled(true);openList(e.getPlayer(),0);}
    @EventHandler public void click(InventoryClickEvent e){
        if(!(e.getWhoClicked() instanceof Player p)||!(e.getInventory().getHolder() instanceof MenuHolder h))return;e.setCancelled(true);if(e.getClickedInventory()!=e.getInventory())return;ItemStack it=e.getCurrentItem();if(it==null||!it.hasItemMeta())return;String action=it.getItemMeta().getPersistentDataContainer().get(menuKey,PersistentDataType.STRING);if(action==null)return;
        if(action.startsWith("detail:"))openDetail(p,action.substring(7));else if(action.startsWith("page:"))openList(p,Integer.parseInt(action.substring(5)));else if(action.equals("stats"))openStats(p);else if(action.equals("back"))openList(p,0);else if(action.startsWith("main:")||action.startsWith("sub:")){
            Profile v=profile(p);boolean main=action.startsWith("main:");String id=action.substring(main?5:4);
            if(main&&!v.main.isBlank()&&!p.hasPermission("irondominion.classes.change")){tell(p,"Your main class is already bound. An administrator must grant irondominion.classes.change to change it.");return;}
            if(main){v.main=id;v.rank=Rank.BEGINNER;v.xp=0;}else{if(id.equals(v.main)){tell(p,"Your sub-class must be different from your main class.");return;}v.sub=id;}
            saveData();applyBonuses(p,v);tell(p,(main?"Main class":"Sub-class")+" bound: "+name(id));openDetail(p,id);
        }
    }
    @EventHandler public void drag(InventoryDragEvent e){if(e.getInventory().getHolder() instanceof MenuHolder)e.setCancelled(true);}
    @Override public boolean onCommand(CommandSender s,Command c,String label,String[] a){
        if(c.getName().equalsIgnoreCase("soulbook")){if(!(s instanceof Player p)){tell(s,"Players only.");return true;}giveSoulBook(p);openList(p,0);return true;}
        if(a.length==0||a[0].equalsIgnoreCase("help")){tell(s,"/class list [page] | choose <id> | sub <id> | stats | progress | saint | /soulbook");return true;}
        if(a[0].equalsIgnoreCase("list")){if(s instanceof Player p)openList(p,a.length>1?Math.max(0,parse(a[1],1)-1):0);else for(ClassDef d:catalog.values())tell(s,d.id+" — "+d.name);return true;}
        if(!(s instanceof Player p)){tell(s,"Players only.");return true;}Profile v=profile(p);
        if(a[0].equalsIgnoreCase("stats")){openStats(p);return true;}
        if(a[0].equalsIgnoreCase("choose")||a[0].equalsIgnoreCase("sub")){if(a.length<2){openList(p,0);return true;}String id=String.join("_",Arrays.copyOfRange(a,1,a.length)).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","_");if(!catalog.containsKey(id)){tell(p,"Unknown class ID. Open /soulbook to browse the codex.");return true;}if(a[0].equalsIgnoreCase("choose")){if(!v.main.isBlank()&&!p.hasPermission("irondominion.classes.change")){tell(p,"Main class is bound; an admin must grant change permission.");return true;}v.main=id;v.rank=Rank.BEGINNER;v.xp=0;}else{if(id.equals(v.main)){tell(p,"Sub-class must differ from main class.");return true;}v.sub=id;}saveData();applyBonuses(p,v);tell(p,"Bound: "+name(id));return true;}
        if(a[0].equalsIgnoreCase("progress")){tell(p,"Class XP: "+v.xp+" • Next rank: "+v.rank.next().label+" at "+v.rank.nextAt+" XP.");return true;}
        if(a[0].equalsIgnoreCase("saint")){if(v.rank!=Rank.GRANDMASTER){tell(p,"Only Grandmasters may petition for one of the Five Saint seats.");return true;}synchronized(saintSeats){for(UUID id:saintSeats.values())if(id.equals(p.getUniqueId())){tell(p,"You already hold a Saint seat.");return true;}for(int n=1;n<=5;n++)if(!saintSeats.containsKey(n)){saintSeats.put(n,p.getUniqueId());v.rank=Rank.SAINT;saveData();tell(p,"Seat "+n+" recognizes your name. You are one of the Five Saints.");return true;}}tell(p,"All Five Saint seats are occupied. The Sixth remains unspoken.");return true;}
        tell(p,"Unknown command. Use /class help.");return true;
    }
    private int parse(String s,int d){try{return Integer.parseInt(s);}catch(Exception e){return d;}}
    @Override public List<String> onTabComplete(CommandSender s,Command c,String a,String[] args){if(args.length==1)return List.of("help","list","choose","sub","stats","progress","saint");if(args.length>=2&&(args[0].equalsIgnoreCase("choose")||args[0].equalsIgnoreCase("sub")))return catalog.keySet().stream().filter(x->x.startsWith(args[1].toLowerCase(Locale.ROOT))).limit(30).toList();return Collections.emptyList();}
    private enum Rank{BEGINNER("Beginner",0,100),APPRENTICE("Apprentice",100,300),MASTER("Master",300,700),GRANDMASTER("Grandmaster",700,1500),SAINT("Saint",1500,Integer.MAX_VALUE);final String label;final int min,nextAt;Rank(String l,int m,int n){label=l;min=m;nextAt=n;}Rank next(){return values()[Math.min(ordinal()+1,4)];}}
    private static final class ClassDef{final String id,name,archetype,aspect,originLore,temperament,combatIdentity,benefits,drawbacks,signatureAbility,partyRole,roleplayGuidance;final Map<String,String> ranks;ClassDef(String id,String name,String archetype,String aspect,String originLore,String temperament,String combatIdentity,String benefits,String drawbacks,String signatureAbility,String partyRole,String roleplayGuidance,Map<String,String> ranks){this.id=id;this.name=name;this.archetype=archetype;this.aspect=aspect;this.originLore=originLore;this.temperament=temperament;this.combatIdentity=combatIdentity;this.benefits=benefits;this.drawbacks=drawbacks;this.signatureAbility=signatureAbility;this.partyRole=partyRole;this.roleplayGuidance=roleplayGuidance;this.ranks=ranks;}}
    private static final class Stats{int might,agility,vitality,intellect,spirit;Stats(int m,int a,int v,int i,int s){might=m;agility=a;vitality=v;intellect=i;spirit=s;}static Stats roll(){var r=ThreadLocalRandom.current();return new Stats(r.nextInt(5,11),r.nextInt(5,11),r.nextInt(5,11),r.nextInt(5,11),r.nextInt(5,11));}}
    private static final class Profile{String main="",sub="";int xp;Rank rank=Rank.BEGINNER;boolean rolled;Stats stats=Stats.roll();}
    private static final class MenuHolder implements InventoryHolder{final String type,id;final int page;Inventory inventory;MenuHolder(String t,int p,String i){type=t;page=p;id=i;}public Inventory getInventory(){return inventory;}}
}