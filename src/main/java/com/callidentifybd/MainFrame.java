package com.callidentifybd;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
 private final CardLayout layout=new CardLayout();
 private final JPanel screens=new JPanel(layout);
 private final Color navy=new Color(8, thirty(),  seventy());
 private final Color blue=new Color(0,105,225);
 private final Color bg=new Color(239,245,255);
 private String user="Guest";

 private static int thirty(){return 34;} private static int seventy(){return 78;}
 public MainFrame(){
  setTitle("CallIdentify BD");setSize(1000,650);setMinimumSize(new Dimension(850,550));
  setDefaultCloseOperation(EXIT_ON_CLOSE);setLocationRelativeTo(null);
  screens.add(splash(),"splash");screens.add(welcome(),"welcome");screens.add(login(),"login");
  screens.add(dashboard(),"dashboard");screens.add(search(),"search");screens.add(contacts(),"contacts");screens.add(history(),"history");
  add(screens);setVisible(true);layout.show(screens,"splash");
  Timer t=new Timer(1400,e->layout.show(screens,"welcome"));t.setRepeats(false);t.start();
 }
 private JLabel title(String s,int n,Color c){JLabel l=new JLabel(s);l.setFont(new Font("Segoe UI",Font.BOLD,n));l.setForeground(c);return l;}
 private JButton btn(String s){JButton b=new JButton(s);b.setFont(new Font("Segoe UI",Font.BOLD,14));b.setBackground(blue);b.setForeground(Color.WHITE);b.setFocusPainted(false);b.setBorder(new EmptyBorder(10,18,10,18));return b;}
 private JPanel splash(){
  JPanel p=new JPanel(new GridBagLayout());p.setBackground(navy);JPanel b=new JPanel();b.setOpaque(false);b.setLayout(new BoxLayout(b,BoxLayout.Y_AXIS));
  JLabel icon=title("☎",76,Color.CYAN),name=title("CallIdentify BD",38,Color.WHITE),sub=title("Know Who's Calling...",17,Color.WHITE);
  icon.setAlignmentX(.5f);name.setAlignmentX(.5f);sub.setAlignmentX(.5f);
  JProgressBar bar=new JProgressBar();bar.setIndeterminate(true);bar.setMaximumSize(new Dimension(250,12));
  b.add(icon);b.add(name);b.add(Box.createVerticalStrut(8));b.add(sub);b.add(Box.createVerticalStrut(25));b.add(bar);p.add(b);return p;
 }
 private JPanel welcome(){
  JPanel p=new JPanel(new GridBagLayout());p.setBackground(navy);JPanel b=new JPanel();b.setOpaque(false);b.setLayout(new BoxLayout(b,BoxLayout.Y_AXIS));
  JLabel icon=title("☎",75,Color.CYAN),h=title("Welcome to CallIdentify BD",32,Color.WHITE);
  JLabel d=new JLabel("Smart Caller ID and Unknown Number Identification System");d.setForeground(Color.WHITE);d.setFont(new Font("Segoe UI",0,16));
  JButton go=btn("Get Started  →");icon.setAlignmentX(.5f);h.setAlignmentX(.5f);d.setAlignmentX(.5f);go.setAlignmentX(.5f);
  go.addActionListener(e->layout.show(screens,"login"));b.add(icon);b.add(h);b.add(Box.createVerticalStrut(12));b.add(d);b.add(Box.createVerticalStrut(35));b.add(go);p.add(b);return p;
 }
 private JPanel login(){
  JPanel p=plain();JPanel f=new JPanel(new GridBagLayout());f.setBackground(Color.WHITE);f.setBorder(new EmptyBorder(30,50,30,50));
  GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(9,8,9,8);g.fill=GridBagConstraints.HORIZONTAL;
  JTextField u=new JTextField(20);JPasswordField pw=new JPasswordField(20);
  g.gridx=0;g.gridy=0;g.gridwidth=2;f.add(title("Login / Sign Up",25,navy),g);g.gridwidth=1;
  g.gridy++;f.add(new JLabel("Username"),g);g.gridx=1;f.add(u,g);g.gridx=0;g.gridy++;f.add(new JLabel("Password"),g);g.gridx=1;f.add(pw,g);
  JButton in=btn("Login"),up=btn("Sign Up"),guest=btn("Continue as Guest");
  g.gridx=0;g.gridy++;f.add(in,g);g.gridx=1;f.add(up,g);g.gridx=0;g.gridy++;g.gridwidth=2;f.add(guest,g);
  up.addActionListener(e->{if(u.getText().isBlank()||pw.getPassword().length==0){msg("Enter username and password.");return;}msg(Database.register(u.getText().trim(),new String(pw.getPassword()))?"Account created. Now login.":"Could not create account. Username may already exist.");});
  in.addActionListener(e->{if(Database.login(u.getText().trim(),new String(pw.getPassword()))){user=u.getText().trim();show("dashboard");}else msg("Login failed. Sign up first or continue as Guest.");});
  guest.addActionListener(e->{user="Guest";show("dashboard");});p.add(f,BorderLayout.CENTER);return p;
 }
 private JPanel plain(){JPanel p=new JPanel(new BorderLayout(15,15));p.setBackground(bg);p.setBorder(new EmptyBorder(25,28,25,28));return p;}
 private JPanel dashboard(){
  JPanel p=plain();p.add(title("Dashboard",30,navy),BorderLayout.NORTH);JPanel grid=new JPanel(new GridLayout(2,3,15,15));grid.setOpaque(false);
  grid.add(tile("☎  Search Number","Validate an unknown phone number","search"));
  grid.add(tile("♙  Contacts","Add, edit and delete contacts","contacts"));
  grid.add(tile("⚑  Spam Labels","Review contacts marked as potential spam","contacts"));
  grid.add(tile("◷  Search History","View previous searches","history"));
  grid.add(tile("☎  Simulated Incoming Call","Demonstrate an incoming call","simulate"));
  JLabel banner=title("CallIdentify BD  |  Stay Safe, Stay Informed!",22,Color.WHITE);
  JPanel bottom=new JPanel(new GridBagLayout());bottom.setBackground(navy);bottom.add(banner);
  p.add(grid,BorderLayout.CENTER);p.add(bottom,BorderLayout.SOUTH);return nav(p);
 }
 private JPanel tile(String h,String d,String dest){
  JPanel p=new JPanel();p.setBackground(Color.WHITE);p.setBorder(new EmptyBorder(25,25,25,25));p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
  p.add(title(h,21,blue));p.add(Box.createVerticalStrut(12));p.add(new JLabel(d));p.add(Box.createVerticalStrut(18));
  JButton b=btn("Open");b.addActionListener(e->show(dest));p.add(b);return p;
 }
 private JPanel search(){
  JPanel p=plain();p.add(title("Search Phone Number",28,navy),BorderLayout.NORTH);
  JPanel box=new JPanel(new BorderLayout(12,12));box.setBackground(Color.WHITE);box.setBorder(new EmptyBorder(22,22,22,22));
  JTextField number=new JTextField();number.setFont(new Font("Segoe UI",0,18));number.setBorder(BorderFactory.createTitledBorder("Phone number, e.g. +8801XXXXXXXXX"));
  JButton go=btn("Search");JPanel top=new JPanel(new BorderLayout(8,8));top.setOpaque(false);top.add(number);top.add(go,BorderLayout.EAST);
  JTextArea result=new JTextArea("Enter a number and click Search.");result.setEditable(false);result.setFont(new Font("Segoe UI",0,16));result.setLineWrap(true);result.setWrapStyleWord(true);result.setBorder(new EmptyBorder(15,15,15,15));
  box.add(top,BorderLayout.NORTH);box.add(new JScrollPane(result));p.add(box);go.addActionListener(e->{
   String n=number.getText().trim();if(!n.matches("\\+?[0-9 ()-]{7,20}")){msg("Enter a valid-looking phone number.");return;}
   go.setEnabled(false);result.setText("Checking number...");
   new SwingWorker<String,Void>(){protected String doInBackground()throws Exception{
    String[] saved=Database.find(n);String api=ApiService.validate(n);
    return (saved==null?"No saved contact found.":"Saved contact: "+saved[0]+"\nCategory: "+saved[1]+"\n\n")+api;
   }protected void done(){try{String a=get();result.setText(a);Database.addHistory(n,"Checked",a);}catch(Exception ex){result.setText("Could not check number: "+ex.getMessage());Database.addHistory(n,"API Error",ex.getMessage());}go.setEnabled(true);}}.execute();
  });return nav(p);
 }
 private JPanel contacts(){
  JPanel p=plain();p.add(title("Contact Management",28,navy),BorderLayout.NORTH);
  String[] cols={"ID","Name","Phone Number","Category"};DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
  JTable table=new JTable(m);table.setRowHeight(28);Runnable refresh=()->{m.setRowCount(0);for(String[] r:Database.contacts())m.addRow(r);};
  JButton add=btn("+ Add Contact"),edit=btn("Edit Selected"),del=btn("Delete Selected");JPanel actions=new JPanel(new FlowLayout(0));actions.setOpaque(false);actions.add(add);actions.add(edit);actions.add(del);
  add.addActionListener(e->contactDialog(null,refresh));edit.addActionListener(e->{int r=table.getSelectedRow();if(r<0){msg("Select a contact.");return;}contactDialog(new String[]{m.getValueAt(r,0).toString(),m.getValueAt(r,1).toString(),m.getValueAt(r,2).toString(),m.getValueAt(r,3).toString()},refresh);});
  del.addActionListener(e->{int r=table.getSelectedRow();if(r<0){msg("Select a contact.");return;}Database.deleteContact(Integer.parseInt(m.getValueAt(r,0).toString()));refresh.run();});
  p.add(new JScrollPane(table));p.add(actions,BorderLayout.SOUTH);refresh.run();return nav(p);
 }
 private void contactDialog(String[] old,Runnable refresh){
  JTextField n=new JTextField(old==null?"":old[1]),ph=new JTextField(old==null?"":old[2]);JComboBox<String> cat=new JComboBox<>(new String[]{"Normal Caller","Potential Spam"});if(old!=null)cat.setSelectedItem(old[3]);
  JPanel f=new JPanel(new GridLayout(0,1,5,5));f.add(new JLabel("Name"));f.add(n);f.add(new JLabel("Phone"));f.add(ph);f.add(new JLabel("Category"));f.add(cat);
  if(JOptionPane.showConfirmDialog(this,f,old==null?"Add Contact":"Edit Contact",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
   boolean ok;if(old==null)ok=Database.saveContact(n.getText().trim(),ph.getText().trim(),cat.getSelectedItem().toString());
   else {Database.updateContact(Integer.parseInt(old[0]),n.getText().trim(),ph.getText().trim(),cat.getSelectedItem().toString());ok=true;}
   if(!ok)msg("Could not save. Check phone number; it may already exist.");refresh.run();
  }
 }
 private JPanel history(){
  JPanel p=plain();p.add(title("Search History",28,navy),BorderLayout.NORTH);
  String[] cols={"Phone Number","Result","Details","Date"};DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
  JTable t=new JTable(m);t.setRowHeight(26);Runnable refresh=()->{m.setRowCount(0);for(String[] r:Database.history())m.addRow(r);};refresh.run();
  JButton clear=btn("Clear History");clear.addActionListener(e->{if(JOptionPane.showConfirmDialog(this,"Clear all history?")==JOptionPane.YES_OPTION){Database.clearHistory();refresh.run();}});
  p.add(new JScrollPane(t));p.add(clear,BorderLayout.SOUTH);return nav(p);
 }
 private JPanel nav(JPanel content){
  JPanel outer=new JPanel(new BorderLayout());JPanel side=new JPanel(new GridLayout(0,1,5,8));side.setBackground(navy);side.setBorder(new EmptyBorder(18,12,18,12));side.setPreferredSize(new Dimension(185,0));
  side.add(title("☎ CallIdentify BD",17,Color.WHITE));navButton(side,"Dashboard","dashboard");navButton(side,"Search Number","search");navButton(side,"Contacts","contacts");navButton(side,"Search History","history");
  JButton out=new JButton("Logout");out.addActionListener(e->show("welcome"));side.add(out);outer.add(side,BorderLayout.WEST);outer.add(content);return outer;
 }
 private void navButton(JPanel p,String text,String target){JButton b=new JButton(text);b.setHorizontalAlignment(SwingConstants.LEFT);b.addActionListener(e->show(target));p.add(b);}
 private void show(String name){
  if(name.equals("simulate")){
   String number=JOptionPane.showInputDialog(this,"Enter a phone number to simulate an incoming call:");
   if(number!=null && !number.isBlank()){
    String[] saved=Database.find(number.trim());
    String who=saved==null?"Unknown Caller":saved[0]+" ("+saved[1]+")";
    JOptionPane.showMessageDialog(this,"INCOMING CALL\\n\\n"+who+"\\n"+number+"\\n\\nThis is a desktop simulation only.","CallIdentify BD",JOptionPane.INFORMATION_MESSAGE);
   }
   return;
  }
  layout.show(screens,name);
}
 private void msg(String s){JOptionPane.showMessageDialog(this,s,"CallIdentify BD",JOptionPane.INFORMATION_MESSAGE);}
}