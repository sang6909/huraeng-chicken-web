package egovframework.hoprestaurant.common.util;

import java.io.*;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/file")
public class FileController {

	@Value("${Globals.MenuUploadPath}")
	private String menuUploadPath; // C:/upload/menu

	@RequestMapping("/menuImage.do")
	public void menuImage(@RequestParam("yyyy") String yyyy, @RequestParam("mm") String mm,
			@RequestParam("dd") String dd, @RequestParam("name") String name, HttpServletResponse response)
			throws Exception {

		yyyy = (yyyy == null) ? "" : yyyy.replaceAll("[^0-9]", "");
		mm = (mm == null) ? "" : mm.replaceAll("[^0-9]", "");
		dd = (dd == null) ? "" : dd.replaceAll("[^0-9]", "");
		name = (name == null) ? "" : name.replaceAll("[^a-zA-Z0-9._-]", "");

		File file = new File(menuUploadPath, yyyy + File.separator + mm + File.separator + dd + File.separator + name);

		if (!file.exists()) {
			response.setStatus(404);
			return;
		}

		String lower = name.toLowerCase();
		if (lower.endsWith(".png"))
			response.setContentType("image/png");
		else if (lower.endsWith(".jpg") || lower.endsWith(".jpeg"))
			response.setContentType("image/jpeg");
		else if (lower.endsWith(".webp"))
			response.setContentType("image/webp");
		else if (lower.endsWith(".gif"))
			response.setContentType("image/gif");
		else
			response.setContentType("application/octet-stream");

		response.setHeader("Cache-Control", "public, max-age=31536000");

		BufferedInputStream in = null;
		BufferedOutputStream out = null;
		try {
			in = new BufferedInputStream(new FileInputStream(file));
			out = new BufferedOutputStream(response.getOutputStream());
			byte[] buf = new byte[8192];
			int len;
			while ((len = in.read(buf)) != -1)
				out.write(buf, 0, len);
			out.flush();
		} finally {
			try {
				if (in != null)
					in.close();
			} catch (Exception e) {
			}
			try {
				if (out != null)
					out.close();
			} catch (Exception e) {
			}
		}
	}
}
