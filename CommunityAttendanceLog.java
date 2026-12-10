package cal;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.List;


public class CommunityAttendanceLog extends JFrame {

    static final Color BLUE = new Color(0x2563EB), BG = new Color(0xF5F7FB), INK = new Color(0x0F172A),
            MUTED = new Color(0x64748B), LINE = new Color(0xE2E8F0), RED = new Color(0xDC2626),
            REDBG = new Color(0xFEF2F2), CHIP = new Color(0xEFF4FF), HINT = new Color(0x94A3B8);
    static final String DOT = "  \u00B7  ";
    static final DateTimeFormatter LONG = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH);
    static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);

    static Font font(int style, float size) { return new Font("SansSerif", style, 1).deriveFont(style, size); }

    static JLabel lbl(String t, int style, float size, Color c) {
        JLabel l = new JLabel(t);
        l.setFont(font(style, size));
        l.setForeground(c);
        return l;
    }

    static <T extends JComponent> T fw(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    static Component gap(int h) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setPreferredSize(new Dimension(1, h));
        p.setMinimumSize(new Dimension(1, h));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        return p;
    }

    static void aa(Graphics2D g) { g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); }

    static Color shade(Color c) {
        return new Color((int) (c.getRed() * 0.92), (int) (c.getGreen() * 0.92), (int) (c.getBlue() * 0.92));
    }

    static void clickable(JComponent c, Runnable r) {
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { r.run(); }
        });
    }

    static JLabel link(String t, Color c, float size, Runnable r) {
        JLabel l = lbl(t, Font.BOLD, size, c);
        clickable(l, r);
        return l;
    }

    static int pct(int a, int b) { return b == 0 ? 0 : Math.round(100f * a / b); }

    static class Round extends JPanel {
        final Color fill, stroke;
        final int arc;
        Round(Color fill, Color stroke, int arc) {
            this.fill = fill; this.stroke = stroke; this.arc = arc;
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(fill);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            if (stroke != null) { g.setColor(stroke); g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc); }
            g.dispose();
            super.paintComponent(g0);
        }
    }

    static Round card(Color fill) {
        Round r = new Round(fill, fill.equals(Color.WHITE) ? LINE : null, 16);
        r.setLayout(new BorderLayout(12, 0));
        r.setBorder(new EmptyBorder(12, 12, 12, 12));
        return r;
    }

    static class TopCard extends JPanel {
        TopCard() { setOpaque(false); }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(Color.WHITE);
            g.fillRoundRect(0, 0, getWidth(), getHeight() + 40, 36, 36);
            g.dispose();
        }
    }

    static class VPanel extends JPanel implements Scrollable {
        VPanel() { setLayout(new BoxLayout(this, BoxLayout.Y_AXIS)); setOpaque(false); }
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 80; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    static class RButton extends JButton {
        final Color bg, stroke;
        boolean over;
        RButton(String text, Color bg, Color fg, Color stroke) {
            super(text);
            this.bg = bg; this.stroke = stroke;
            setForeground(fg);
            setFont(font(Font.BOLD, 14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { over = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { over = false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(over ? shade(bg) : bg);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            if (stroke != null) { g.setColor(stroke); g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12); }
            g.dispose();
            super.paintComponent(g0);
        }
    }

    static class RoundBorder implements Border {
        final int arc; final Color col;
        RoundBorder(int arc, Color col) { this.arc = arc; this.col = col; }
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            g2.setColor(c.hasFocus() ? BLUE : col);
            g2.drawRoundRect(x, y, w - 1, h - 1, arc, arc);
            g2.dispose();
        }
        public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
        public boolean isBorderOpaque() { return false; }
    }

    static void styleField(JTextComponent c) {
        c.setOpaque(false);
        c.setFont(font(0, 14));
        c.setForeground(INK);
        c.setCaretColor(INK);
        c.setBorder(new CompoundBorder(new RoundBorder(12, LINE), new EmptyBorder(0, 12, 0, 12)));
        c.setPreferredSize(new Dimension(100, 46));
        c.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { c.repaint(); }
            @Override public void focusLost(FocusEvent e) { c.repaint(); }
        });
    }

    static void paintFieldBg(JComponent c, Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        aa(g2);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 12, 12);
        g2.dispose();
    }

    static void paintHint(JTextComponent c, Graphics g, String hint) {
        if (c.getDocument().getLength() > 0) return;
        Graphics2D g2 = (Graphics2D) g.create();
        aa(g2);
        g2.setColor(HINT);
        g2.setFont(c.getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(hint, c.getInsets().left, (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }

    static class Field extends JTextField {
        final String hint;
        Field(String hint) { this.hint = hint; styleField(this); }
        @Override protected void paintComponent(Graphics g) { paintFieldBg(this, g); super.paintComponent(g); paintHint(this, g, hint); }
    }

    static class PField extends JPasswordField {
        final String hint;
        PField(String hint) { this.hint = hint; styleField(this); }
        @Override protected void paintComponent(Graphics g) { paintFieldBg(this, g); super.paintComponent(g); paintHint(this, g, hint); }
    }

    static class Logo extends JComponent {
        Logo() { setPreferredSize(new Dimension(66, 66)); }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(BLUE);
            g.fillRoundRect(0, 0, 65, 65, 20, 20);
            g.setColor(Color.WHITE);
            g.setFont(font(Font.BOLD, 22));
            FontMetrics fm = g.getFontMetrics();
            g.drawString("CAL", (66 - fm.stringWidth("CAL")) / 2, (66 - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }

    static class Rule extends JComponent {
        Rule() { setPreferredSize(new Dimension(20, 16)); }
        @Override protected void paintComponent(Graphics g) {
            g.setColor(LINE);
            g.drawLine(0, getHeight() / 2, getWidth(), getHeight() / 2);
        }
    }

    static class GIcon implements Icon {
        public int getIconWidth() { return 18; }
        public int getIconHeight() { return 18; }
        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setStroke(new BasicStroke(3.2f));
            int ox = x + 2, oy = y + 2, d = 14;
            g.setColor(new Color(0xEA4335)); g.drawArc(ox, oy, d, d, 45, 100);
            g.setColor(new Color(0xFBBC05)); g.drawArc(ox, oy, d, d, 145, 80);
            g.setColor(new Color(0x34A853)); g.drawArc(ox, oy, d, d, 225, 95);
            g.setColor(new Color(0x4285F4)); g.drawArc(ox, oy, d, d, 320, 50); g.drawLine(x + 9, y + 9, x + 16, y + 9);
            g.dispose();
        }
    }

    static void drawIcon(Graphics2D g, int kind, int cx, int cy, int size) {
        int h = size / 2;
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (kind) {
            case 0:
                g.drawPolyline(new int[]{cx - h, cx, cx + h}, new int[]{cy, cy - h, cy}, 3);
                g.drawPolyline(new int[]{cx - h + 3, cx - h + 3, cx + h - 3, cx + h - 3}, new int[]{cy, cy + h, cy + h, cy}, 4);
                break;
            case 1:
                g.drawRoundRect(cx - h, cy - h + 2, 2 * h, 2 * h - 2, 4, 4);
                g.drawLine(cx - h, cy - 1, cx + h, cy - 1);
                g.drawLine(cx - h / 2, cy - h, cx - h / 2, cy - h + 3);
                g.drawLine(cx + h / 2, cy - h, cx + h / 2, cy - h + 3);
                break;
            case 2:
                g.drawOval(cx - h / 2, cy - h, h, h);
                g.drawArc(cx - h, cy + 1, 2 * h, 2 * h, 0, 180);
                break;
            case 3:
                g.drawRoundRect(cx - h + 2, cy - h, 2 * h - 4, 2 * h, 4, 4);
                g.drawLine(cx - h / 2 + 1, cy - 2, cx + h / 2 - 1, cy - 2);
                g.drawLine(cx - h / 2 + 1, cy + 2, cx + h / 2 - 1, cy + 2);
                break;
            default:
                g.drawArc(cx - h + 2, cy - h, 2 * h - 4, 2 * h - 2, 0, 180);
                g.drawLine(cx - h + 2, cy - 1, cx - h, cy + h - 3);
                g.drawLine(cx + h - 2, cy - 1, cx + h, cy + h - 3);
                g.drawLine(cx - h, cy + h - 3, cx + h, cy + h - 3);
                g.fillOval(cx - 2, cy + h - 1, 4, 4);
        }
    }

    static class Badge extends JComponent {
        final String text; final int icon, size; final Color fill, fg, stroke;
        Badge(String text, int icon, Color fill, Color fg, Color stroke, int size) {
            this.text = text; this.icon = icon; this.fill = fill; this.fg = fg; this.stroke = stroke; this.size = size;
            Dimension d = new Dimension(size, size);
            setPreferredSize(d); setMinimumSize(d); setMaximumSize(d);
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(fill);
            g.fillOval(0, 0, size - 1, size - 1);
            if (stroke != null) { g.setColor(stroke); g.drawOval(0, 0, size - 1, size - 1); }
            g.setColor(fg);
            if (icon >= 0) drawIcon(g, icon, size / 2, size / 2, 16);
            else {
                g.setFont(font(Font.BOLD, size * 0.34f));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(text, (size - fm.stringWidth(text)) / 2, (size - fm.getHeight()) / 2 + fm.getAscent());
            }
            g.dispose();
        }
    }

    static class Bars extends JComponent {
        final List<String> labels = new ArrayList<>();
        final List<Integer> vals = new ArrayList<>();
        Bars() { setPreferredSize(new Dimension(300, 170)); }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            int w = getWidth(), h = getHeight(), n = vals.size();
            if (n == 0) {
                g.setColor(MUTED); g.setFont(font(0, 12));
                g.drawString("No sessions held yet.", 8, 24);
                g.dispose();
                return;
            }
            int base = h - 22, top = 22, slot = w / n, bw = Math.min(38, slot - 14);
            for (int i = 0; i < n; i++) {
                int bh = (int) ((base - top) * vals.get(i) / 100.0);
                int x = i * slot + (slot - bw) / 2;
                g.setColor(CHIP); g.fillRoundRect(x, top, bw, base - top, 8, 8);
                g.setColor(BLUE); g.fillRoundRect(x, base - bh, bw, Math.max(bh, 2), 8, 8);
                g.setFont(font(Font.BOLD, 10.5f)); g.setColor(INK);
                String v = vals.get(i) + "%";
                g.drawString(v, x + (bw - g.getFontMetrics().stringWidth(v)) / 2, top - 6);
                g.setFont(font(0, 10)); g.setColor(MUTED);
                String l = labels.get(i);
                g.drawString(l, x + (bw - g.getFontMetrics().stringWidth(l)) / 2, h - 6);
            }
            g.dispose();
        }
    }

    static class Member implements Serializable {
        int id; String name; String phone = "";
        String initials() {
            String[] p = name.trim().split("\\s+");
            String s = p[0].substring(0, 1) + (p.length > 1 ? p[1].substring(0, 1) : "");
            return s.toUpperCase();
        }
    }

    static class Session implements Serializable {
        int id; String title, time, place; LocalDate date;
    }

    static class Store implements Serializable {
        List<Member> members = new ArrayList<>();
        List<Session> sessions = new ArrayList<>();
        Set<String> present = new HashSet<>();
        int nextMember = 1, nextSession = 1;
    }

    static Session mk(Store s, String title, LocalDate d, String time, String place) {
        Session x = new Session();
        x.id = s.nextSession++; x.title = title; x.date = d; x.time = time; x.place = place;
        s.sessions.add(x);
        return x;
    }

    private Store db;
    private final Path DATA = Paths.get("cal_data.ser");

    private Store seed() {
        Store s = new Store();
        String[] names = {"Jamie Morales", "Ana Reyes", "Marco Santos", "Lea Cruz", "Paolo Garcia",
                "Rina Dela Cruz", "Ben Torres", "Grace Lim", "Carlo Ramos", "Mia Flores"};
        for (String n : names) { Member m = new Member(); m.id = s.nextMember++; m.name = n; s.members.add(m); }
        LocalDate t = LocalDate.now();
        String[][] past = {{"Community Meeting", "5:00 PM", "Town Hall"}, {"Youth Bible Study", "6:30 PM", "Fellowship Hall"},
                {"Volunteer Training", "9:00 AM", "Main Office"}, {"Outreach Day", "8:00 AM", "Community Center"}};
        Random r = new Random(7);
        for (int i = 0; i < past.length; i++) {
            Session x = mk(s, past[i][0], t.minusDays(28 - 7 * i), past[i][1], past[i][2]);
            for (Member m : s.members) {
                boolean here = m.id == 1 ? i == 0 : r.nextInt(100) < 80;
                if (here) s.present.add(x.id + ":" + m.id);
            }
        }
        mk(s, "Youth Bible Study", t.plusDays(1), "6:30 PM", "Fellowship Hall");
        mk(s, "Volunteer Training", t.plusDays(3), "9:00 AM", "Main Office");
        mk(s, "Community Meeting", t.plusDays(8), "5:00 PM", "Town Hall");
        return s;
    }

    private void loadDb() {
        if (Files.exists(DATA)) {
            try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(DATA))) {
                db = (Store) in.readObject();
                return;
            } catch (Exception ignored) { }
        }
        db = seed();
        persist();
    }

    private void persist() {
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(DATA))) {
            out.writeObject(db);
        } catch (IOException ignored) { }
    }

    // ---------- Queries ----------
    private String key(int s, int m) { return s + ":" + m; }
    private boolean was(Session s, Member m) { return db.present.contains(key(s.id, m.id)); }
    private LocalDate today() { return LocalDate.now(); }

    private boolean held(Session s) {
        if (s.date.isBefore(today())) return true;
        for (Member m : db.members) if (was(s, m)) return true;
        return false;
    }

    private List<Session> heldSessions() {
        List<Session> l = new ArrayList<>();
        for (Session s : db.sessions) if (held(s)) l.add(s);
        l.sort((a, b) -> b.date.compareTo(a.date));
        return l;
    }

    private List<Session> upcoming() {
        List<Session> l = new ArrayList<>();
        for (Session s : db.sessions) if (!s.date.isBefore(today())) l.add(s);
        l.sort((a, b) -> a.date.compareTo(b.date));
        return l;
    }

    private int attendedCount(Session s) {
        int n = 0;
        for (Member m : db.members) if (was(s, m)) n++;
        return n;
    }

    private int attendedFor(Member m) {
        int n = 0;
        for (Session s : heldSessions()) if (was(s, m)) n++;
        return n;
    }

    private int streak(Member m) {
        int n = 0;
        for (Session s : heldSessions()) { if (was(s, m)) break; n++; }
        return n;
    }

    private List<Member> atRisk() {
        List<Member> l = new ArrayList<>();
        for (Member m : db.members) if (streak(m) >= 3) l.add(m);
        l.sort((a, b) -> streak(b) - streak(a));
        return l;
    }

    private String weekRate() {
        int sess = 0, att = 0;
        LocalDate from = today().minusDays(7);
        for (Session s : heldSessions()) if (!s.date.isBefore(from)) { sess++; att += attendedCount(s); }
        if (sess == 0 || db.members.isEmpty()) return "\u2014";
        return pct(att, sess * db.members.size()) + "%";
    }

    private String greeting() {
        int h = LocalTime.now().getHour();
        return h < 12 ? "Good morning," : h < 18 ? "Good afternoon," : "Good evening,";
    }

    private void msg(String m) { JOptionPane.showMessageDialog(this, m, "CAL", JOptionPane.INFORMATION_MESSAGE); }

    private final CardLayout rootCards = new CardLayout();
    private final JPanel root = new JPanel(rootCards);
    private final JPanel tabHost = new JPanel(new BorderLayout());
    private Nav[] navs;
    private String tab = "home";
    private String userName = "Ken";
    private Field emailField;
    private PField passField;
    private JLabel loginError;

    class Nav extends JComponent {
        final String name, label; final int kind; boolean active;
        Nav(String name, String label, int kind) {
            this.name = name; this.label = label; this.kind = kind;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) { showTab(Nav.this.name); }
            });
        }
        @Override public Dimension getPreferredSize() { return new Dimension(80, 60); }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(active ? BLUE : HINT);
            drawIcon(g, kind, getWidth() / 2, 22, 17);
            g.setFont(font(active ? Font.BOLD : 0, 10.5f));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(label, (getWidth() - fm.stringWidth(label)) / 2, 50);
            g.dispose();
        }
    }

    public CommunityAttendanceLog() {
        super("CAL - Community Attendance Log");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        loadDb();
        root.add(buildLogin(), "login");
        root.add(buildApp(), "app");
        root.setPreferredSize(new Dimension(390, 800));
        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JComponent buildLogin() {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(BG);

        JPanel head = new JPanel(new GridBagLayout());
        head.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0; g.insets = new Insets(56, 0, 14, 0); head.add(new Logo(), g);
        g.gridy = 1; g.insets = new Insets(0, 0, 6, 0); head.add(lbl("Welcome back", Font.BOLD, 22, INK), g);
        g.gridy = 2; g.insets = new Insets(0, 0, 34, 0); head.add(lbl("Sign in to track your community attendance", 0, 13, MUTED), g);
        screen.add(head, BorderLayout.NORTH);

        TopCard card = new TopCard();
        card.setLayout(new BorderLayout());
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(30, 24, 0, 24));

        emailField = new Field("you@example.com");
        passField = new PField("\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022");
        loginError = lbl(" ", 0, 12, RED);

        form.add(fw(lbl("Email address", Font.BOLD, 12, INK)));
        form.add(gap(6));
        form.add(fw(emailField));
        form.add(gap(16));
        form.add(fw(lbl("Password", Font.BOLD, 12, INK)));
        form.add(gap(6));
        form.add(fw(passField));
        form.add(gap(8));
        JPanel forgot = new JPanel(new BorderLayout());
        forgot.setOpaque(false);
        forgot.add(link("Forgot password?", BLUE, 12, () -> msg("A password reset link would be sent to the email you entered (demo)."))
                , BorderLayout.EAST);
        form.add(fw(forgot));
        form.add(gap(14));
        form.add(fw(loginError));
        form.add(gap(6));

        RButton login = new RButton("Log In", BLUE, Color.WHITE, null);
        login.setPreferredSize(new Dimension(100, 48));
        Runnable doLogin = () -> login(emailField.getText().trim(), new String(passField.getPassword()));
        login.addActionListener(e -> doLogin.run());
        emailField.addActionListener(e -> passField.requestFocusInWindow());
        passField.addActionListener(e -> doLogin.run());
        form.add(fw(login));
        form.add(gap(20));

        JPanel dv = new JPanel(new GridBagLayout());
        dv.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.weightx = 1; dv.add(new Rule(), c);
        c.gridx = 1; c.weightx = 0; c.insets = new Insets(0, 10, 0, 10); dv.add(lbl("or continue with", 0, 11, MUTED), c);
        c.gridx = 2; c.weightx = 1; c.insets = new Insets(0, 0, 0, 0); dv.add(new Rule(), c);
        form.add(fw(dv));
        form.add(gap(16));

        RButton google = new RButton("Google", Color.WHITE, INK, LINE);
        google.setIcon(new GIcon());
        google.setIconTextGap(8);
        google.setPreferredSize(new Dimension(100, 48));
        google.addActionListener(e -> enter("Ken"));
        form.add(fw(google));
        form.add(gap(24));

        JPanel su = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        su.setOpaque(false);
        su.add(lbl("Don't have an account?", 0, 12.5f, MUTED));
        su.add(link("Sign up", BLUE, 12.5f, () -> msg("This demo has no account server.\nLog in with any email address and a password of 4+ characters.")));
        form.add(fw(su));

        card.add(form, BorderLayout.NORTH);
        screen.add(card, BorderLayout.CENTER);
        return screen;
    }

    private void login(String email, String pass) {
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") || pass.length() < 4) {
            loginError.setText("Enter a valid email and a password (4+ characters).");
            return;
        }
        String base = email.substring(0, email.indexOf('@')).split("[._\\-+]")[0];
        enter(base.isEmpty() ? "Friend" : base.substring(0, 1).toUpperCase() + base.substring(1).toLowerCase());
    }

    private void enter(String name) {
        userName = name;
        loginError.setText(" ");
        passField.setText("");
        showTab("home");
        rootCards.show(root, "app");
    }

    private JComponent buildApp() {
        JPanel app = new JPanel(new BorderLayout());
        app.setBackground(BG);
        tabHost.setBackground(BG);
        app.add(tabHost, BorderLayout.CENTER);
        JPanel bar = new JPanel(new GridLayout(1, 4));
        bar.setBackground(Color.WHITE);
        bar.setBorder(new MatteBorder(1, 0, 0, 0, LINE));
        navs = new Nav[]{new Nav("home", "Home", 0), new Nav("sessions", "Sessions", 1),
                new Nav("members", "Members", 2), new Nav("reports", "Reports", 3)};
        for (Nav n : navs) bar.add(n);
        app.add(bar, BorderLayout.SOUTH);
        return app;
    }

    private void showTab(String t) {
        tab = t;
        for (Nav n : navs) { n.active = n.name.equals(t); n.repaint(); }
        JComponent c;
        switch (t) {
            case "sessions": c = buildSessions(); break;
            case "members": c = buildMembers(); break;
            case "reports": c = buildReports(); break;
            default: c = buildHome();
        }
        tabHost.removeAll();
        tabHost.add(c, BorderLayout.CENTER);
        tabHost.revalidate();
        tabHost.repaint();
    }

    private void refresh() { persist(); showTab(tab); }

    private JComponent header(JComponent left, JComponent right) {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(Color.WHITE);
        h.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, LINE), new EmptyBorder(14, 16, 14, 16)));
        h.add(left, BorderLayout.WEST);
        if (right != null) h.add(right, BorderLayout.EAST);
        return h;
    }

    private JComponent page(JComponent header, VPanel body) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.add(header, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(body, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.getViewport().setBackground(BG);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private VPanel body() {
        VPanel v = new VPanel();
        v.setBorder(new EmptyBorder(14, 16, 16, 16));
        return v;
    }

    private JComponent titleHeader(String title, JComponent right) {
        JLabel t = lbl(title, Font.BOLD, 18, INK);
        t.setBorder(new EmptyBorder(8, 0, 8, 0));
        return header(t, right);
    }

    private JComponent section(String title, String linkText, Runnable r) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(lbl(title, Font.BOLD, 14, INK), BorderLayout.WEST);
        if (linkText != null) p.add(link(linkText, BLUE, 12, r), BorderLayout.EAST);
        return p;
    }

    private JComponent empty(String text) {
        Round c = card(Color.WHITE);
        JLabel l = lbl(text, 0, 12, MUTED);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        c.setBorder(new EmptyBorder(18, 12, 18, 12));
        c.add(l, BorderLayout.CENTER);
        return c;
    }

    private JComponent stat(String label, String value, Color vc) {
        Round c = card(Color.WHITE);
        c.setLayout(new GridLayout(2, 1, 0, 2));
        c.add(lbl(label, 0, 11, MUTED));
        c.add(lbl(value, Font.BOLD, 22, vc));
        return c;
    }

    // ---------- Home (Index / Dashboard) ----------
    private JComponent buildHome() {
        JPanel left = new JPanel(new GridLayout(2, 1, 0, 0));
        left.setOpaque(false);
        left.add(lbl(greeting(), 0, 12, MUTED));
        left.add(lbl(userName, Font.BOLD, 17, INK));

        Badge bell = new Badge("", 4, Color.WHITE, INK, LINE, 36);
        Badge av = new Badge(userName.substring(0, 1).toUpperCase(), -1, BLUE, Color.WHITE, null, 36);
        clickable(bell, this::notifications);
        clickable(av, () -> {
            JPopupMenu pm = new JPopupMenu();
            JMenuItem who = new JMenuItem("Signed in as " + userName);
            who.setEnabled(false);
            JMenuItem out = new JMenuItem("Sign out");
            out.addActionListener(e -> rootCards.show(root, "login"));
            pm.add(who);
            pm.addSeparator();
            pm.add(out);
            pm.show(av, -120, av.getHeight() + 4);
        });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(bell);
        right.add(av);

        VPanel v = body();
        List<Member> risk = atRisk();
        JPanel stats = new JPanel(new GridLayout(1, 3, 10, 0));
        stats.setOpaque(false);
        stats.add(stat("Members", String.valueOf(db.members.size()), INK));
        stats.add(stat("This Week", weekRate(), INK));
        stats.add(stat("At Risk", String.valueOf(risk.size()), risk.isEmpty() ? INK : RED));
        v.add(fw(stats));
        v.add(gap(14));

        RButton go = new RButton("+   Start Check-In", BLUE, Color.WHITE, null);
        go.setPreferredSize(new Dimension(100, 48));
        go.addActionListener(e -> openCheckIn(null));
        v.add(fw(go));
        v.add(gap(18));

        v.add(fw(section("Upcoming Sessions", "See all", () -> showTab("sessions"))));
        v.add(gap(8));
        List<Session> up = upcoming();
        if (up.isEmpty()) { v.add(fw(empty("No upcoming sessions. Add one in the Sessions tab."))); v.add(gap(8)); }
        for (int i = 0; i < Math.min(3, up.size()); i++) { v.add(fw(sessionRow(up.get(i)))); v.add(gap(8)); }

        v.add(gap(8));
        v.add(fw(section("Needs Follow-Up", null, null)));
        v.add(gap(8));
        if (risk.isEmpty()) v.add(fw(empty("Everyone is on track.")));
        for (Member m : risk) { v.add(fw(followRow(m))); v.add(gap(8)); }
        return page(header(left, right), v);
    }

    private JComponent sessionRow(Session s) {
        Round c = card(Color.WHITE);
        Round chip = new Round(CHIP, null, 12);
        chip.setLayout(new GridLayout(2, 1, 0, 0));
        chip.setPreferredSize(new Dimension(46, 46));
        JLabel mo = lbl(s.date.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH).toUpperCase(), Font.BOLD, 9.5f, BLUE);
        JLabel dy = lbl(String.valueOf(s.date.getDayOfMonth()), Font.BOLD, 15, INK);
        mo.setHorizontalAlignment(SwingConstants.CENTER);
        dy.setHorizontalAlignment(SwingConstants.CENTER);
        mo.setVerticalAlignment(SwingConstants.BOTTOM);
        dy.setVerticalAlignment(SwingConstants.TOP);
        chip.add(mo);
        chip.add(dy);
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.add(chip);

        String sub = held(s) ? s.time + DOT + attendedCount(s) + "/" + db.members.size() + " present"
                : s.time + DOT + s.place;
        JPanel txt = new JPanel(new GridLayout(2, 1, 0, 2));
        txt.setOpaque(false);
        txt.add(lbl(s.title, Font.BOLD, 13, INK));
        txt.add(lbl(sub, 0, 11, MUTED));

        c.add(wrap, BorderLayout.WEST);
        c.add(txt, BorderLayout.CENTER);
        c.add(lbl("\u203A", 0, 20, HINT), BorderLayout.EAST);
        clickable(c, () -> openCheckIn(s));
        return c;
    }

    private JComponent followRow(Member m) {
        Round c = card(REDBG);
        int n = streak(m);
        Badge av = new Badge(m.initials(), -1, new Color(0xFCA5A5), Color.WHITE, null, 36);
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.add(av);
        JPanel txt = new JPanel(new GridLayout(2, 1, 0, 2));
        txt.setOpaque(false);
        txt.add(lbl(m.name, Font.BOLD, 13, INK));
        txt.add(lbl("Missed " + n + " sessions in a row", 0, 11, RED));
        RButton msgBtn = new RButton("Message", Color.WHITE, RED, null);
        msgBtn.setFont(font(Font.BOLD, 12));
        msgBtn.setPreferredSize(new Dimension(84, 30));
        msgBtn.addActionListener(e -> message(m, n));
        JPanel bw = new JPanel(new GridBagLayout());
        bw.setOpaque(false);
        bw.add(msgBtn);
        c.add(wrap, BorderLayout.WEST);
        c.add(txt, BorderLayout.CENTER);
        c.add(bw, BorderLayout.EAST);
        return c;
    }

    private void notifications() {
        List<Member> r = atRisk();
        if (r.isEmpty()) { msg("You're all caught up. No members need follow-up."); return; }
        StringBuilder sb = new StringBuilder(r.size() + " member(s) need follow-up:\n");
        for (Member m : r) sb.append("\n- ").append(m.name).append(" (missed ").append(streak(m)).append(" in a row)");
        msg(sb.toString());
    }

    private void message(Member m, int streak) {
        String text = "Hi " + m.name.split("\\s+")[0] + ", we've missed you at our last "
                + (streak > 0 ? String.valueOf(streak) : "few")
                + " sessions. Is everything okay? We'd love to see you again - let us know if you need anything!";
        JTextArea a = new JTextArea(text, 6, 28);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(font(0, 13));
        String[] o = {"Copy message", "Close"};
        int c = JOptionPane.showOptionDialog(this, new JScrollPane(a),
                "Message " + m.name + (m.phone.isEmpty() ? "" : DOT + m.phone),
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, o, o[0]);
        if (c == 0) Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(a.getText()), null);
    }

    // ---------- Check-in dialog ----------
    private void openCheckIn(Session pre) {
        List<Session> opts = new ArrayList<>(upcoming());
        if (pre != null && !opts.contains(pre)) opts.add(0, pre);
        if (opts.isEmpty()) { msg("Add a session first (Sessions tab, + New)."); return; }

        final JDialog d = new JDialog(this, "Start Check-In", true);
        JComboBox<Session> box = new JComboBox<>(opts.toArray(new Session[0]));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foc) {
                Component c = super.getListCellRendererComponent(l, v, i, sel, foc);
                if (v instanceof Session) {
                    Session s = (Session) v;
                    setText(s.title + DOT + s.date.format(LONG) + ", " + s.time);
                }
                return c;
            }
        });
        if (pre != null) box.setSelectedItem(pre);

        Map<Integer, JCheckBox> boxes = new LinkedHashMap<>();
        Session first = (Session) box.getSelectedItem();
        for (Member m : db.members) {
            JCheckBox cb = new JCheckBox(m.name, was(first, m));
            cb.setFont(font(0, 13));
            cb.setOpaque(false);
            cb.setAlignmentX(Component.LEFT_ALIGNMENT);
            boxes.put(m.id, cb);
        }
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Color.WHITE);
        Field search = new Field("Search members");
        Runnable fill = () -> {
            list.removeAll();
            String q = search.getText().trim().toLowerCase();
            for (Member m : db.members) if (q.isEmpty() || m.name.toLowerCase().contains(q)) list.add(boxes.get(m.id));
            list.revalidate();
            list.repaint();
        };
        fill.run();
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { fill.run(); }
            public void removeUpdate(DocumentEvent e) { fill.run(); }
            public void changedUpdate(DocumentEvent e) { fill.run(); }
        });
        box.addActionListener(e -> {
            Session s = (Session) box.getSelectedItem();
            for (Member m : db.members) boxes.get(m.id).setSelected(was(s, m));
        });

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.add(fw(lbl("Session", Font.BOLD, 12, INK)));
        top.add(gap(4));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        top.add(box);
        top.add(gap(10));
        top.add(fw(search));
        top.add(gap(8));
        JPanel tools = new JPanel(new BorderLayout());
        tools.setOpaque(false);
        tools.add(lbl("Mark who is present", 0, 12, MUTED), BorderLayout.WEST);
        tools.add(link("Select all", BLUE, 12, () -> { for (JCheckBox cb : boxes.values()) cb.setSelected(true); }), BorderLayout.EAST);
        top.add(fw(tools));

        RButton save = new RButton("Save check-in", BLUE, Color.WHITE, null);
        save.setPreferredSize(new Dimension(130, 40));
        save.addActionListener(e -> {
            Session s = (Session) box.getSelectedItem();
            for (Member m : db.members) {
                if (boxes.get(m.id).isSelected()) db.present.add(key(s.id, m.id));
                else db.present.remove(key(s.id, m.id));
            }
            d.dispose();
            refresh();
        });
        RButton cancel = new RButton("Cancel", Color.WHITE, INK, LINE);
        cancel.setPreferredSize(new Dimension(80, 40));
        cancel.addActionListener(e -> d.dispose());
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        btns.add(cancel);
        btns.add(save);
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(link("Delete session", RED, 12, () -> {
            Session s = (Session) box.getSelectedItem();
            if (JOptionPane.showConfirmDialog(d, "Delete \"" + s.title + "\" and its attendance?", "Delete session",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                db.sessions.remove(s);
                db.present.removeIf(k -> k.startsWith(s.id + ":"));
                d.dispose();
                refresh();
            }
        }), BorderLayout.WEST);
        south.add(btns, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(16, 16, 14, 16));
        content.add(top, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(list);
        sp.setBorder(new LineBorder(LINE));
        content.add(sp, BorderLayout.CENTER);
        content.add(south, BorderLayout.SOUTH);
        d.setContentPane(content);
        d.setSize(380, 560);
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    // ---------- Sessions tab ----------
    private JComponent buildSessions() {
        RButton add = new RButton("+ New", BLUE, Color.WHITE, null);
        add.setFont(font(Font.BOLD, 12));
        add.setPreferredSize(new Dimension(72, 32));
        add.addActionListener(e -> newSession());
        JPanel w = new JPanel(new GridBagLayout());
        w.setOpaque(false);
        w.add(add);

        VPanel v = body();
        List<Session> up = upcoming();
        v.add(fw(section("Upcoming", null, null)));
        v.add(gap(8));
        if (up.isEmpty()) { v.add(fw(empty("No upcoming sessions."))); v.add(gap(8)); }
        for (Session s : up) { v.add(fw(sessionRow(s))); v.add(gap(8)); }
        v.add(gap(8));
        v.add(fw(section("Past", null, null)));
        v.add(gap(8));
        boolean any = false;
        for (Session s : heldSessions()) {
            if (up.contains(s)) continue;
            any = true;
            v.add(fw(sessionRow(s)));
            v.add(gap(8));
        }
        if (!any) v.add(fw(empty("No past sessions yet.")));
        return page(titleHeader("Sessions", w), v);
    }

    private void newSession() {
        JTextField t = new JTextField(), d = new JTextField(today().plusDays(1).toString()),
                tm = new JTextField("6:30 PM"), pl = new JTextField();
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 4));
        p.add(new JLabel("Title")); p.add(t);
        p.add(new JLabel("Date (yyyy-MM-dd)")); p.add(d);
        p.add(new JLabel("Time")); p.add(tm);
        p.add(new JLabel("Location")); p.add(pl);
        while (true) {
            int r = JOptionPane.showConfirmDialog(this, p, "New session", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) return;
            try {
                if (t.getText().trim().isEmpty()) throw new IllegalArgumentException("Title is required.");
                LocalDate dt = LocalDate.parse(d.getText().trim());
                mk(db, t.getText().trim(), dt, tm.getText().trim(), pl.getText().trim());
                refresh();
                return;
            } catch (DateTimeParseException ex) {
                msg("Use the date format yyyy-MM-dd, for example " + today().plusDays(1) + ".");
            } catch (IllegalArgumentException ex) {
                msg(ex.getMessage());
            }
        }
    }

    // ---------- Members tab ----------
    private JComponent buildMembers() {
        RButton add = new RButton("+ Add", BLUE, Color.WHITE, null);
        add.setFont(font(Font.BOLD, 12));
        add.setPreferredSize(new Dimension(72, 32));
        add.addActionListener(e -> addMember());
        JPanel w = new JPanel(new GridBagLayout());
        w.setOpaque(false);
        w.add(add);

        VPanel v = body();
        List<Member> ms = new ArrayList<>(db.members);
        ms.sort((a, b) -> a.name.compareToIgnoreCase(b.name));
        int held = heldSessions().size();
        if (ms.isEmpty()) v.add(fw(empty("No members yet. Tap + Add.")));
        for (Member m : ms) {
            boolean risk = streak(m) >= 3;
            Round c = card(Color.WHITE);
            Badge av = new Badge(m.initials(), -1, risk ? new Color(0xFCA5A5) : CHIP, risk ? Color.WHITE : BLUE, null, 40);
            JPanel wrap = new JPanel(new GridBagLayout());
            wrap.setOpaque(false);
            wrap.add(av);
            int a = attendedFor(m);
            JPanel txt = new JPanel(new GridLayout(2, 1, 0, 2));
            txt.setOpaque(false);
            txt.add(lbl(m.name, Font.BOLD, 13, INK));
            txt.add(lbl("Attended " + a + " of " + held + (risk ? DOT + "At risk" : ""), 0, 11, risk ? RED : MUTED));
            c.add(wrap, BorderLayout.WEST);
            c.add(txt, BorderLayout.CENTER);
            c.add(lbl(held == 0 ? "\u2014" : pct(a, held) + "%", Font.BOLD, 14, risk ? RED : INK), BorderLayout.EAST);
            clickable(c, () -> memberMenu(m));
            v.add(fw(c));
            v.add(gap(8));
        }
        return page(titleHeader("Members", w), v);
    }

    private void addMember() {
        JTextField n = new JTextField(), ph = new JTextField();
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 4));
        p.add(new JLabel("Full name")); p.add(n);
        p.add(new JLabel("Phone (optional)")); p.add(ph);
        int r = JOptionPane.showConfirmDialog(this, p, "Add member", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        if (n.getText().trim().isEmpty()) { msg("Name is required."); return; }
        Member m = new Member();
        m.id = db.nextMember++;
        m.name = n.getText().trim();
        m.phone = ph.getText().trim();
        db.members.add(m);
        refresh();
    }

    private void memberMenu(Member m) {
        int n = streak(m);
        String[] o = {"Message", "Remove", "Cancel"};
        int c = JOptionPane.showOptionDialog(this,
                m.name + (m.phone.isEmpty() ? "" : "\n" + m.phone) + (n > 0 ? "\nMissed " + n + " in a row" : ""),
                "Member", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, o, o[0]);
        if (c == 0) message(m, n);
        else if (c == 1 && JOptionPane.showConfirmDialog(this, "Remove " + m.name + " and their attendance?", "Remove member",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            db.members.remove(m);
            db.present.removeIf(k -> k.endsWith(":" + m.id));
            refresh();
        }
    }

    // ---------- Reports tab ----------
    private JComponent buildReports() {
        List<Session> hs = new ArrayList<>(heldSessions());
        int total = 0;
        for (Session s : hs) total += attendedCount(s);
        String overall = hs.isEmpty() || db.members.isEmpty() ? "\u2014" : pct(total, hs.size() * db.members.size()) + "%";

        VPanel v = body();
        JPanel stats = new JPanel(new GridLayout(1, 3, 10, 0));
        stats.setOpaque(false);
        stats.add(stat("Overall", overall, INK));
        stats.add(stat("Sessions", String.valueOf(hs.size()), INK));
        stats.add(stat("Check-ins", String.valueOf(total), INK));
        v.add(fw(stats));
        v.add(gap(14));

        Bars bars = new Bars();
        List<Session> recent = new ArrayList<>(hs.subList(0, Math.min(6, hs.size())));
        recent.sort((a, b) -> a.date.compareTo(b.date));
        for (Session s : recent) {
            bars.labels.add(s.date.format(SHORT));
            bars.vals.add(pct(attendedCount(s), db.members.size()));
        }
        Round chart = card(Color.WHITE);
        chart.setLayout(new BorderLayout(0, 8));
        chart.add(lbl("Attendance by session", Font.BOLD, 13, INK), BorderLayout.NORTH);
        chart.add(bars, BorderLayout.CENTER);
        v.add(fw(chart));
        v.add(gap(14));

        List<Member> risk = atRisk();
        v.add(fw(section("At-risk members", null, null)));
        v.add(gap(8));
        if (risk.isEmpty()) v.add(fw(empty("Everyone is on track.")));
        for (Member m : risk) { v.add(fw(followRow(m))); v.add(gap(8)); }
        v.add(gap(8));

        RButton ex = new RButton("Export attendance CSV", Color.WHITE, BLUE, LINE);
        ex.setPreferredSize(new Dimension(100, 46));
        ex.addActionListener(e -> exportCsv());
        v.add(fw(ex));
        return page(titleHeader("Reports", null), v);
    }

    private static String q(String s) { return "\"" + s.replace("\"", "\"\"") + "\""; }

    private void exportCsv() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("attendance_export.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        List<Session> hs = new ArrayList<>(heldSessions());
        hs.sort((a, b) -> a.date.compareTo(b.date));
        StringBuilder sb = new StringBuilder("Member");
        for (Session s : hs) sb.append(',').append(q(s.title + " " + s.date));
        sb.append(",Total\n");
        for (Member m : db.members) {
            sb.append(q(m.name));
            int t = 0;
            for (Session s : hs) { boolean p = was(s, m); if (p) t++; sb.append(',').append(p ? 1 : 0); }
            sb.append(',').append(t).append('\n');
        }
        try {
            Files.write(fc.getSelectedFile().toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
            msg("Exported to " + fc.getSelectedFile().getAbsolutePath());
        } catch (IOException ex) {
            msg("Export failed: " + ex.getMessage());
        }
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        System.setProperty("swing.boldMetal", "false");
        SwingUtilities.invokeLater(() -> new CommunityAttendanceLog().setVisible(true));
    }
}
