// Author: Mballa Ndzana (Team 11) | Part: app
package com.team11.mballandzana;

import com.team1.chiajunior_essemekeren.ReportService;
import com.team10.benogonoah_kouechiecalix_kufejesse_medjilenkuie.ProfitService;
import com.team12.members_to_add.StaffService;
import com.team2.steve.ProductDAO;
import com.team2.steve.SqliteProductDAO;
import com.team2.steve.SqliteTransactionDAO;
import com.team2.steve.SqliteUserDAO;
import com.team2.steve.TransactionDAO;
import com.team2.steve.UserDAO;
import com.team2.diabel.Database;
import com.team2.diabel.SampleData;
import com.team2.fatia.SearchService;
import com.team3.eyebejoseph_kengnekalu_camillapegue_donlapbatista.ConnectionManager;
import com.team4.mangabelinga_belabela_kamalben_barackmoukouang.TransactionService;
import com.team5.awamark_fozohroyce_kwalarvictory_immaculatefutela.StockService;
import com.team6.atimlionel_azehbright.AuthService;
import com.team8.baiyeako_eyongtarh.SummaryService;
import com.team9.mawabokounou_lipemlidjobmbock_angonibarbine_bwamlouis.ShareService;

/** The ONE place where every part of the app is created and connected. */
public class AppContext {
    public static ConnectionManager connection;
    public static ProductDAO productDAO;
    public static UserDAO userDAO;
    public static TransactionDAO transactionDAO;
    public static SearchService search;
    public static StockService stock;
    public static AuthService auth;
    public static StaffService staff;
    public static TransactionService history;
    public static SummaryService summary;
    public static ProfitService profit;
    public static ReportService report;
    public static ShareService share;

    public static void init() {
        connection = new ConnectionManager();
        connection.resolve();                       // shared / local / offline?
        Database.init(connection.getDbPath());      // open file + create tables

        productDAO = new SqliteProductDAO();
        userDAO = new SqliteUserDAO();
        transactionDAO = new SqliteTransactionDAO();
        SampleData.seedIfEmpty(userDAO, productDAO, transactionDAO);

        auth = new AuthService(userDAO);
        search = new SearchService(productDAO);
        stock = new StockService(productDAO, transactionDAO);
        staff = new StaffService(userDAO, auth);
        history = new TransactionService(transactionDAO);
        summary = new SummaryService(productDAO, transactionDAO);
        profit = new ProfitService(transactionDAO);
        report = new ReportService(productDAO, transactionDAO, summary, profit);
        share = new ShareService();
    }
}
