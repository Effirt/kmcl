package cd.cc.effirt.kinastminecraftlauncher.util;

import cd.cc.effirt.kinastminecraftlauncher.KmclLogHelper;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class XmlUtil {
    public static List<String> readVersionTags(String s) {
        List<String> ls = new ArrayList<>();
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            dbf.setFeature("http://xml.org/sax/features/external-general-entities", false);
            dbf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            Document d = dbf.newDocumentBuilder().parse(new ByteArrayInputStream(s.getBytes(StandardCharsets.UTF_8)));
            NodeList nl = d.getElementsByTagName("version");
            for (int i = 0; i < nl.getLength(); i++) {
                String s1 = nl.item(i).getTextContent().trim();
                if (!s1.isEmpty()) ls.add(s1);
            }
        } catch (Exception e) {
            KmclLogHelper.warn("Failed to parse maven-metadata.xml: {}", e.getMessage());
        }
        return ls;
    }
}