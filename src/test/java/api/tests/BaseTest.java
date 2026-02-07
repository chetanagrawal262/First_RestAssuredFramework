package api.tests;

import api.auth.TokenManager;
import api.utilities.ExcelUtils;
import api.utilities.EnvironmentReader;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Parameters;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public abstract class BaseTest {

    protected String clientEnv;
    protected String clientName;
    protected String envPart;
    protected String baseUrl;
    protected String token;

    @Parameters({"clientEnv"})
    @BeforeClass(alwaysRun = true)
    public void init(String clientEnv) {

        this.clientEnv = clientEnv.trim();

        List<String> knownEnvs = List.of("SUPPORT", "QA", "UAT", "DEV", "PROD");

        String detectedEnv = null;
        String detectedClient = clientEnv;

        for (String env : knownEnvs) {
            String suffix = "_" + env;
            if (clientEnv.endsWith(suffix)) {
                detectedEnv = env;
                detectedClient = clientEnv.substring(0, clientEnv.length() - suffix.length());
                break;
            }
        }

        
        if (detectedEnv == null) {
            detectedEnv = clientEnv;
            detectedClient = clientEnv;
        }

        this.clientName = detectedClient;
        this.envPart = detectedEnv;

        // Auth
        String authFile = "src/test/resources/testdata/AuthConfig.xlsx";
        Map<String, String> auth =
                ExcelUtils.getRowDataByKey("TokenData", "clientEnv", clientEnv, authFile);

        String username = auth.getOrDefault("username", "");
        String password = auth.getOrDefault("password", "");

        //Base URL 
        String envFile = "src/test/resources/testdata/EnvironmentConfig.xlsx";
        baseUrl = EnvironmentReader.getBaseURLByEnv(envPart, envFile);

        // Token
        token = TokenManager.getToken(clientEnv,clientName,baseUrl,username,password);
        System.out.println("[BaseTest] clientEnv=" + clientEnv +" | clientName=" + clientName +" | env=" + envPart +" | baseUrl=" + baseUrl);        
                
                 
       
    }
}
