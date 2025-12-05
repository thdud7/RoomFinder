package pages;

import javax.swing.*;
import java.awt.*;

public class CommonFrame extends JFrame {
    public CommonFrame() {
        setTitle("Where to live?");
        setSize(1200,800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(commonNavBar(), BorderLayout.NORTH);
    }

    private JComponent commonNavBar(){
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(new Color(0,102,179));
        nav.setPreferredSize(new Dimension(0, 80));

        JLabel title = new JLabel("🏠  어디에 살지?");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 0));

        JLabel user = new JLabel(getCurrentUserName() + " 님"); //사용자 이름 받아오는거 추가하기
        user.setForeground(Color.WHITE);
        user.setFont(new Font("SansSerif", Font.PLAIN, 16));
        user.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 20));

        nav.add(title, BorderLayout.WEST);
        nav.add(user, BorderLayout.EAST);

        return nav;
    }

    protected String getCurrentUserName() {
        return "컴공21"; // 테스트용. 추후 교체 가능
    }
}
