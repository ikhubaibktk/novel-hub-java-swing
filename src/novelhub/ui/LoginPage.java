package novelhub.ui;

import novelhub.model.User;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class LoginPage extends Page {
    private final JTextField username = Widgets.style(new JTextField(18));
    private final JPasswordField password = Widgets.style(new JPasswordField(18));
    private final JCheckBox author = new JCheckBox("I am an author (new accounts)");
    private final JLabel message = Widgets.label(" ", Theme.font(13), Theme.BRONZE);
    private final JButton login;

    public LoginPage(App app) {
        super(app);
        author.setOpaque(false);
        author.setForeground(Theme.MUTED);
        author.setFocusPainted(false);
        login = Widgets.button("Log In", Theme.BLUE, e -> submit(false));
        JButton create = Widgets.button("Create Account", Theme.GREEN, e -> submit(true));

        JPanel form = Widgets.panel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 5, 0);
        JLabel logo = new JLabel(new ImageIcon(Art.logo(120)), SwingConstants.CENTER);
        JLabel name = Widgets.label("Novel Hub", Theme.bold(32), Theme.TEXT);
        name.setHorizontalAlignment(SwingConstants.CENTER);
        for (JComponent item : new JComponent[]{logo, name,
                Widgets.label("Username", Theme.font(13), Theme.MUTED), username,
                Widgets.label("Password", Theme.font(13), Theme.MUTED), password,
                login, author, create, message}) {
            form.add(item, c);
        }
        add(form, BorderLayout.CENTER);
    }

    private void submit(boolean register) {
        String name = username.getText().trim();
        String pass = new String(password.getPassword());
        try {
            User user = register ? app.users().register(name, pass, author.isSelected())
                    : app.users().login(name, pass);
            app.signIn(user);
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        } catch (IOException e) {
            message.setText("Could not access accounts: " + e.getMessage());
        }
    }

    @Override
    public void onShow() {
        getRootPane().setDefaultButton(login);
        username.requestFocusInWindow();
    }
}
