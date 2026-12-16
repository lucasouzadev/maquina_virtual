package br.com.ebac.modulo29;
import java.sql.*;
public final class Conexao { private Conexao(){} public static Connection abrir() throws SQLException { return DriverManager.getConnection(System.getenv().getOrDefault("DB_URL","jdbc:postgresql://localhost:5432/ebac"),System.getenv().getOrDefault("DB_USER","postgres"),System.getenv().getOrDefault("DB_PASSWORD","postgres")); } }
