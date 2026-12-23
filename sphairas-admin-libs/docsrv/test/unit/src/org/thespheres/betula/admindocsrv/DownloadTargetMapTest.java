package org.thespheres.betula.admindocsrv;

import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import javax.xml.bind.JAXBContext;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

public class DownloadTargetMapTest {

    @Test
    public void preservesFilesThroughJaxbRoundTrip() throws Exception {
        final String xml = "<files>"
                + "<file file=\"report.pdf\" owner=\"project\" time=\"2026-12-21 10:11:12\"/>"
                + "<file file=\"other.pdf\" time=\"2026-12-20 09:08:07\"/>"
                + "</files>";
        final JAXBContext context = JAXBContext.newInstance(DownloadTargetMap.class);
        final DownloadTargetMap map = (DownloadTargetMap) context.createUnmarshaller().unmarshal(new StringReader(xml));

        assertEquals(Collections.singletonList("report.pdf"), map.forOwner("project"));
        assertEquals(Collections.singletonList("other.pdf"), map.forOwner(null));
        assertEquals(LocalDateTime.of(2026, 12, 21, 10, 11, 12), map.find("report.pdf").getTime());

        map.set("new.pdf", "project", LocalDateTime.of(2026, 12, 22, 1, 2, 3));
        final StringWriter output = new StringWriter();
        context.createMarshaller().marshal(map, output);
        final Element root = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new InputSource(new StringReader(output.toString()))).getDocumentElement();
        assertEquals("files", root.getTagName());
        final NodeList files = root.getElementsByTagName("file");
        assertEquals(3, files.getLength());
        final Element added = (Element) files.item(2);
        assertEquals("new.pdf", added.getAttribute("file"));
        assertEquals("project", added.getAttribute("owner"));
        assertEquals("2026-12-22 01:02:03", added.getAttribute("time"));

        final DownloadTargetMap restored = (DownloadTargetMap) context.createUnmarshaller()
                .unmarshal(new StringReader(output.toString()));
        assertEquals(Arrays.asList("report.pdf", "new.pdf"), restored.forOwner("project"));
        assertEquals(Collections.singletonList("other.pdf"), restored.forOwner(null));
    }
}
