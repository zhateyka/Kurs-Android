package ru.study.kurs;
public class Checks {
    static void test(String name,boolean ok){
        if(!ok)throw new AssertionError(name);
        System.out.println("PASS "+name);
    }
    static String row(String c,int n,String v){
        return "<Valute><CharCode>"+c+"</CharCode><Value>"+v+"</Value><Nominal>"+n+"</Nominal></Valute>";
    }
    public static void main(String[] args)throws Exception{
        String x="<ValCurs Date='01.01.2026'>"+row("USD",1,"90,00")+row("EUR",1,"100")+row("JPY",100,"60")+"</ValCurs>";
        Rates r=Feed.parse(x);
        test("12 digits",r.convert("999999999999","RUB","RUB").equals("999999999999,00"));
        test("4 decimals",r.convert("0,0001","EUR","RUB").equals("0,01"));
        test("JPY reverse",r.convert("300","JPY","USD").equals("2,00"));
        for(String invalid:new String[]{"1.00001","1e5","   "}) {
            boolean failed=false;
            try { r.convert(invalid,"USD","RUB"); } catch(IllegalArgumentException ex){failed=true;}
            test("reject ["+invalid+"]",failed);
        }
        String[] cases={x.replace("USD","GBP"),x.replace("EUR","GBP"),x.replace("JPY","EUR"),x.replace("90,00","0"),x.replace("01.01.2026","2026")};
        String[] names={"missing USD","missing EUR","duplicate currency","zero rate","date format"};
        for(int i=0;i<cases.length;i++){
            boolean failed=false;
            try { Feed.parse(cases[i]); } catch(java.io.IOException|IllegalArgumentException ex){failed=true;}
            test(names[i],failed);
        }
        test("date",r.date.equals("01.01.2026"));
        test("cross",r.convert("2","USD","JPY").equals("300,00"));
        test("nominal",r.convert("100","JPY","RUB").equals("60,00"));
        test("comma",r.convert("1,5","EUR","RUB").equals("150,00"));
        test("round",r.convert("1.005","USD","USD").equals("1,01"));
        test("zero",r.convert("0","USD","EUR").equals("0,00"));
        for(String bad:new String[]{"","-1","1,5.2","1234567890123"}){
            boolean rejected=false;
            try{r.convert(bad,"USD","RUB");}catch(IllegalArgumentException ex){rejected=true;}
            test("reject ["+bad+"]",rejected);
        }
        boolean rejected=false;
        try{Feed.parse(x.replace(">100</Nominal>",">0</Nominal>"));}catch(IllegalArgumentException ex){rejected=true;}
        test("invalid nominal",rejected);
        test("EUR to USD",Feed.parse(x).convert("2","EUR","USD").equals("2,22"));
    }
}
