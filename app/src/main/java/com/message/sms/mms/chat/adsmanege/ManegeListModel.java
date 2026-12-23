package com.message.sms.mms.chat.adsmanege;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ManegeListModel {
    public class ProxyData {
        String hostname;
        String port;
        String username;
        String password;
        String url;

        public ProxyData(String hostname, String port, String username, String password, String url) {
            this.hostname = hostname;
            this.port = port;
            this.username = username;
            this.password = password;
            this.url = url;
        }

        public String getHostname() {
            return hostname;
        }

        public void setHostname(String hostname) {
            this.hostname = hostname;
        }

        public String getPort() {
            return port;
        }

        public void setPort(String port) {
            this.port = port;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }


    }
    public List<ProxyData> getRandomFormattedCurlData() {
        List<String> countryList = AppControlPreference.getPro_xy_port();

        List<ProxyData> resultList = new ArrayList<>();

        Pattern fullPattern = Pattern.compile("-U\\s+\\\"([^:\"]+):([^\"]+)\\\"\\s+-x\\s+\\\"([^:\"]+):(\\d+)\\\"\\s+\\\"?([^\\s\"]+)\\\"?");

        Pattern altPattern = Pattern.compile("-x\\s+([^:\\s\"]+):(\\d+)\\s+-U\\s+\\\"([^:\"]+):([^\"]+)\\\"\\s+([^\\s\"]+)");

        for (String line : countryList) {
            Matcher m1 = fullPattern.matcher(line);
            Matcher m2 = altPattern.matcher(line);

            if (m1.find()) {
                String user = m1.group(1);
                String pass = m1.group(2);
                String host = m1.group(3);
                String port = m1.group(4);
                String url = m1.group(5);
                resultList.add(new ProxyData(host,port,user,pass,url));
            } else if (m2.find()) {
                String host = m2.group(1);
                String port = m2.group(2);
                String user = m2.group(3);
                String pass = m2.group(4);
                String url = m2.group(5);
                resultList.add(new ProxyData(host,port,user,pass,url));
            } else {
            }
        }

        Collections.shuffle(resultList); // Make it random
        return resultList;
    }
}
