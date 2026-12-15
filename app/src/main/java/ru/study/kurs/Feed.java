package ru.study.kurs;
import java.io.*;
import java.net.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;

final class Feed {
    static String download() throws IOException {
        HttpURLConnection c = (HttpURLConnection)new URL("https://www.cbr.ru/scripts/XML_daily.asp").openConnection();
        c.setConnectTimeout(6000);
        c.setReadTimeout(8000);
        c.setInstanceFollowRedirects(false);
        try {
            if(c.getResponseCode()!=200) throw new IOException();
            try(Reader in=new InputStreamReader(c.getInputStream(),"windows-1251")) {
                StringBuilder s=new StringBuilder();
                char[] b=new char[4096];
                for(int n;(n=in.read(b))!=-1;) {
                    s.append(b,0,n);
                    if(s.length()>300000) throw new IOException();
                }
                return s.toString();
            }
        } finally { c.disconnect(); }
    }
    private static String field(Element e,String key) {
        return e.getElementsByTagName(key).item(0).getTextContent().trim();
    }
    static Rates parse(String xml) throws Exception {
        if(xml.contains("<!DOCTYPE")) throw new IOException();
        Element root=DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(new org.xml.sax.InputSource(new StringReader(xml))).getDocumentElement();
        String date=root.getAttribute("Date");
        if(!root.getTagName().equals("ValCurs") || !date.matches("[0-9]{2}[.][0-9]{2}[.][0-9]{4}")) throw new IOException();
        Rates r=new Rates(date);
        NodeList list=root.getElementsByTagName("Valute");
        for(int i=0;i<list.getLength();i++){
            Element e=(Element)list.item(i);
            r.add(field(e,"CharCode"),field(e,"Value"),field(e,"Nominal"));
        }
        if(!r.rub.containsKey("USD") || !r.rub.containsKey("EUR")) throw new IOException();
        return r;
    }
}
