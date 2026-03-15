package com.movieticket.admin.ui;

import com.movieticket.admin.model.Movie;
import com.movieticket.admin.persistence.MovieDataManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.UUID;

public class MovieManagementPanel extends JPanel {

    private MovieDataManager movieDataManager;
    private JTable movieTable;
    private DefaultTableModel tableModel;
    private JTextField idField, titleField, genreField, durationField, descriptionField, posterUrlField;
    private JButton addButton, editButton, deleteButton;

    public MovieManagementPanel(MovieDataManager movieDataManager) {
        this.movieDataManager = movieDataManager;
        setLayout(new BorderLayout());

        initUI();
        loadMoviesIntoTable();
    }

    private void initUI() {
        // 表格显示区域
        String[] columnNames = {"ID", "片名", "类型", "时长 (分钟)", "简介", "海报URL"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 表格内容不可编辑
            }
        };
        movieTable = new JTable(tableModel);
        movieTable.setFont(new Font("Microsoft YaHei UI", Font.PLAIN, 14));
        movieTable.setRowHeight(25);
        movieTable.getTableHeader().setFont(new Font("Microsoft YaHei UI", Font.BOLD, 14));
        JScrollPane scrollPane = new JScrollPane(movieTable);
        add(scrollPane, BorderLayout.CENTER);

        // 电影信息输入表单和按钮区域
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("电影信息"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Microsoft YaHei UI", Font.PLAIN, 14);
        Font fieldFont = new Font("Microsoft YaHei UI", Font.PLAIN, 14);

        // 标签和输入框
        int row = 0;
        addFormField(inputPanel, "ID:", idField = new JTextField(), gbc, row++, labelFont, fieldFont, false);
        idField.setEditable(false); // ID由系统生成，不可手动编辑
        addFormField(inputPanel, "片名:", titleField = new JTextField(), gbc, row++, labelFont, fieldFont, true);
        addFormField(inputPanel, "类型:", genreField = new JTextField(), gbc, row++, labelFont, fieldFont, true);
        addFormField(inputPanel, "时长 (分钟):", durationField = new JTextField(), gbc, row++, labelFont, fieldFont, true);
        addFormField(inputPanel, "简介:", descriptionField = new JTextField(), gbc, row++, labelFont, fieldFont, true);
        addFormField(inputPanel, "海报URL:", posterUrlField = new JTextField(), gbc, row++, labelFont, fieldFont, true);

        // 按钮区域
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        addButton = new JButton("添加电影");
        editButton = new JButton("编辑电影");
        deleteButton = new JButton("删除电影");

        addButton.setFont(labelFont);
        editButton.setFont(labelFont);
        deleteButton.setFont(labelFont);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        inputPanel.add(buttonPanel, gbc);

        add(inputPanel, BorderLayout.SOUTH);

        // 添加事件监听器
        addButton.addActionListener(this::addMovie);
        editButton.addActionListener(this::editMovie);
        deleteButton.addActionListener(this::deleteMovie);
        movieTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displaySelectedMovie();
            }
        });
    }

    private void addFormField(JPanel panel, String labelText, JTextField textField, GridBagConstraints gbc, int row, Font labelFont, Font fieldFont, boolean enableEdit) {
        JLabel label = new JLabel(labelText);
        label.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.1;
        panel.add(label, gbc);

        textField.setFont(fieldFont);
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 0.9;
        panel.add(textField, gbc);
    }

    private void loadMoviesIntoTable() {
        tableModel.setRowCount(0); // 清空现有数据
        List<Movie> movies = movieDataManager.loadMovies();
        for (Movie movie : movies) {
            tableModel.addRow(new Object[]{
                    movie.getId(),
                    movie.getTitle(),
                    movie.getGenre(),
                    movie.getDurationMinutes(),
                    movie.getDescription(),
                    movie.getPosterUrl()
            });
        }
    }

    private void addMovie(ActionEvent e) {
        try {
            String id = UUID.randomUUID().toString(); // 生成唯一ID
            String title = titleField.getText().trim();
            String genre = genreField.getText().trim();
            int duration = Integer.parseInt(durationField.getText().trim());
            String description = descriptionField.getText().trim();
            String posterUrl = posterUrlField.getText().trim();

            if (title.isEmpty() || genre.isEmpty() || description.isEmpty()) {
                JOptionPane.showMessageDialog(this, "片名、类型和简介不能为空", "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Movie newMovie = new Movie(id, title, genre, duration, description, posterUrl);
            List<Movie> movies = movieDataManager.loadMovies();
            movies.add(newMovie);
            movieDataManager.saveMovies(movies);
            loadMoviesIntoTable();
            clearFields();
            JOptionPane.showMessageDialog(this, "电影添加成功！");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "时长必须是有效的数字", "输入错误", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "添加电影时发生错误: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editMovie(ActionEvent e) {
        int selectedRow = movieTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的电影", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String id = (String) tableModel.getValueAt(selectedRow, 0);
            String title = titleField.getText().trim();
            String genre = genreField.getText().trim();
            int duration = Integer.parseInt(durationField.getText().trim());
            String description = descriptionField.getText().trim();
            String posterUrl = posterUrlField.getText().trim();

            if (title.isEmpty() || genre.isEmpty() || description.isEmpty()) {
                JOptionPane.showMessageDialog(this, "片名、类型和简介不能为空", "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<Movie> movies = movieDataManager.loadMovies();
            for (int i = 0; i < movies.size(); i++) {
                if (movies.get(i).getId().equals(id)) {
                    movies.get(i).setTitle(title);
                    movies.get(i).setGenre(genre);
                    movies.get(i).setDurationMinutes(duration);
                    movies.get(i).setDescription(description);
                    movies.get(i).setPosterUrl(posterUrl);
                    break;
                }
            }
            movieDataManager.saveMovies(movies);
            loadMoviesIntoTable();
            clearFields();
            JOptionPane.showMessageDialog(this, "电影编辑成功！");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "时长必须是有效的数字", "输入错误", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "编辑电影时发生错误: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteMovie(ActionEvent e) {
        int selectedRow = movieTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的电影", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除选中的电影吗？", "确认删除", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String idToDelete = (String) tableModel.getValueAt(selectedRow, 0);
            List<Movie> movies = movieDataManager.loadMovies();
            movies.removeIf(movie -> movie.getId().equals(idToDelete));
            movieDataManager.saveMovies(movies);
            loadMoviesIntoTable();
            clearFields();
            JOptionPane.showMessageDialog(this, "电影删除成功！");
        }
    }

    private void displaySelectedMovie() {
        int selectedRow = movieTable.getSelectedRow();
        if (selectedRow != -1) {
            idField.setText((String) tableModel.getValueAt(selectedRow, 0));
            titleField.setText((String) tableModel.getValueAt(selectedRow, 1));
            genreField.setText((String) tableModel.getValueAt(selectedRow, 2));
            durationField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 3)));
            descriptionField.setText((String) tableModel.getValueAt(selectedRow, 4));
            posterUrlField.setText((String) tableModel.getValueAt(selectedRow, 5));
        }
    }

    private void clearFields() {
        idField.setText("");
        titleField.setText("");
        genreField.setText("");
        durationField.setText("");
        descriptionField.setText("");
        posterUrlField.setText("");
        movieTable.clearSelection();
    }
}
