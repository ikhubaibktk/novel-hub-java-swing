package novelhub.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** The slide-over menu behind the hamburger button. */
class Drawer extends JPanel {
    Drawer(App app) {
        super(new BorderLayout());
        setOpaque(false);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                setVisible(false);
            }
        });

        JPanel side = new JPanel(new GridBagLayout());
        side.setBackground(Theme.DRAWER);
        side.setPreferredSize(new Dimension(350, 0));
        side.addMouseListener(new MouseAdapter() { }); // clicks inside do not close
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.insets = new Insets(6, 34, 6, 34);
        c.fill = GridBagConstraints.HORIZONTAL;

        JButton close = Widgets.button("X", Theme.DRAWER, e -> setVisible(false));
        c.anchor = GridBagConstraints.EAST;
        c.fill = GridBagConstraints.NONE;
        side.add(close, c);
        c.fill = GridBagConstraints.HORIZONTAL;
        JLabel name = Widgets.label("Novel Hub", Theme.bold(28), Theme.TEXT);
        name.setHorizontalAlignment(SwingConstants.CENTER);
        side.add(name, c);
        JLabel version = Widgets.label("Version 2.0", Theme.font(18), Theme.INPUT);
        version.setHorizontalAlignment(SwingConstants.CENTER);
        side.add(version, c);
        c.insets = new Insets(26, 34, 2, 34);
        side.add(Widgets.label("Developed by :", Theme.bold(16), Theme.TEXT), c);
        c.insets = new Insets(2, 34, 2, 34);
        for (String dev : new String[]{"M. Khubaib"})
            side.add(Widgets.label(dev, Theme.bold(16), Theme.TEXT), c);
        c.insets = new Insets(34, 34, 6, 34);
        side.add(Widgets.button("Import a .txt Novel", Theme.GREEN, e -> {
            setVisible(false);
            app.importNovel();
        }), c);
        c.insets = new Insets(6, 34, 6, 34);
        side.add(Widgets.button("Log Out", Theme.RED, e -> {
            setVisible(false);
            app.logOut();
        }), c);
        c.weighty = 1;
        side.add(Box.createGlue(), c);
        add(side, BorderLayout.EAST);
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
