package templatesTutorial;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;

import java.io.*;
import java.beans.XMLDecoder;
import java.util.List;

public class PrintInvitations {
    public static void main(String[] args) throws Exception {
        /* 1. 读取朋友列表 */
        XMLDecoder decoder = new XMLDecoder(new FileInputStream("friends.xml"));
        List<Person> people = (List<Person>) decoder.readObject();
        decoder.close();

        /* 2. 初始化 Velocity – 使用 classpath 加载模板 */
        VelocityEngine engine = new VelocityEngine();
        engine.setProperty("resource.loader", "classpath");
        engine.setProperty("classpath.resource.loader.class", ClasspathResourceLoader.class.getName());
        engine.init();

        /* 3. 加载 HTML 模板（已包含性别称呼逻辑） */
        Template template = engine.getTemplate("templates/invitation.vm");

        /* 4. 统一输出到 invitations.html（HTML 格式） */
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("invitations.html"))) {
            for (Person person : people) {
                VelocityContext ctx = new VelocityContext();
                ctx.put("person", person);
                ctx.put("address", person.getAddress());
                ctx.put("gender", person.getGender());

                StringWriter sw = new StringWriter();
                template.merge(ctx, sw);
                writer.write(sw.toString());
                writer.write("\n<!-- page break -->\n"); // 方便后期分页
            }
        }
        System.out.println("邀请函已生成到 invitations.html");
    }
}