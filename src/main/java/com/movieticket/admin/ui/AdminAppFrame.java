package com.movieticket.admin.ui;

import com.movieticket.admin.persistence.MovieDataManager;

import javax.swing.*;
import java.awt.*;

public class AdminAppFrame extends JFrame {

    private MovieDataManager movieDataManager;

    public AdminAppFrame() {
        super("电影票管理系统 - 管理员端");

        movieDataManager = new MovieDataManager();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700); // 设置窗口大小
        setLocationRelativeTo(null); // 窗口居中

        initUI();
    }

    private void initUI() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Microsoft YaHei UI", Font.PLAIN, 16));

        // 电影管理面板
        MovieManagementPanel moviePanel = new MovieManagementPanel(movieDataManager);
        tabbedPane.addTab("电影管理", moviePanel);

        // 影厅管理面板 (TODO: 稍后实现)
        // tabbedPane.addTab("影厅管理", new JPanel());

        // 场次管理面板 (TODO: 稍后实现)
        // tabbedPane.addTab("场次管理", new JPanel());

        // 添加选项卡面板到主窗口
        add(tabbedPane, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        // 确保Swing UI在事件调度线程中创建和运行
        SwingUtilities.invokeLater(() -> {
            new AdminAppFrame().setVisible(true);
        });
    }
}
