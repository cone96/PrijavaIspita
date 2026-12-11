/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nemanjav.soa_a.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import nemanjav.soa_a.dao.ResourcesManager;
import nemanjav.soa_a.dao.StudentDAO;
import nemanjav.soa_a.data.PageResult;
import nemanjav.soa_a.data.Student;

/**
 *
 * @author nemvel
 */
public class StudentService {

    private final StudentDAO studentDAO = new StudentDAO();

    public PageResult<Student> getPage(int page, int size)
            throws SQLException {

        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                // Broj i sadržaj stranice čitaju se u istoj transakciji.
                long ukupno = studentDAO.count(con);

                List<Student> studenti =
                        studentDAO.getPage(con, size, page * size);

                con.commit();

                return new PageResult<>(studenti, page, size, ukupno);

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public Student getById(int id) throws SQLException {

        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                Student student = studentDAO.getById(con, id);

                con.commit();

                return student;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void insert(Student student) throws SQLException {

        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                studentDAO.insert(con, student);

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public boolean update(Student student) throws SQLException {

        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                int brojIzmenjenih = studentDAO.update(con, student);

                con.commit();

                return brojIzmenjenih > 0;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                int brojObrisanih = studentDAO.delete(con, id);

                con.commit();

                return brojObrisanih > 0;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}