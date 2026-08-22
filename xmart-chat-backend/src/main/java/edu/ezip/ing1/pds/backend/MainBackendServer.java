package edu.ezip.ing1.pds.backend;

import edu.ezip.ing1.pds.backend.database.DataSource;

import java.io.IOException;
import java.sql.SQLException;

public class MainBackendServer {

    public static void main(String[] args) throws IOException, InterruptedException, SQLException {
        DataSource.initialize();
        final ChatBackendServer chatBackendServer = new ChatBackendServer();
        chatBackendServer.start();
    }

}
