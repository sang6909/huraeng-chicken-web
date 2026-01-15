package egovframework.hoprestaurant.board.web;

import java.io.File;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import egovframework.hoprestaurant.board.service.BoardService;
import egovframework.hoprestaurant.vo.BoardFileVO;

@Controller
@RequestMapping("/board/file")
public class BoardFileController {

	@Resource(name = "boardService")
	private BoardService boardService;

	@Value("${Globals.BoardUploadPath}")
	private String boardUploadPath;

	@RequestMapping(value = "/uploadImage.do", method = RequestMethod.POST)
	@ResponseBody
	public Map<String, Object> uploadImage(@RequestParam("image") MultipartFile image,
			@RequestParam(value = "boardType", required = false) String boardType, HttpServletRequest request)
			throws Exception {

		Map<String, Object> res = new HashMap<String, Object>();

		if (image == null || image.isEmpty()) {
			res.put("ok", false);
			res.put("msg", "파일이 없습니다.");
			return res;
		}

		String ct = image.getContentType();
		if (ct == null || !ct.startsWith("image/")) {
			res.put("ok", false);
			res.put("msg", "이미지 파일만 업로드 가능합니다.");
			return res;
		}

		if (boardType == null || boardType.trim().isEmpty())
			boardType = "common";
		boardType = boardType.replaceAll("[^a-zA-Z0-9_-]", "");

		if (boardUploadPath == null || boardUploadPath.trim().isEmpty()) {
			res.put("ok", false);
			res.put("msg", "Globals.BoardUploadPath 설정이 없습니다.");
			return res;
		}

		String yyyy = new SimpleDateFormat("yyyy").format(new Date());
		String mm = new SimpleDateFormat("MM").format(new Date());

		File dir = new File(boardUploadPath, boardType + File.separator + yyyy + File.separator + mm);
		if (!dir.exists())
			dir.mkdirs();

		String original = image.getOriginalFilename();
		String ext = "png";
		if (original != null && original.lastIndexOf('.') > -1) {
			ext = original.substring(original.lastIndexOf('.') + 1).toLowerCase();
		}
		if (!(ext.equals("jpg") || ext.equals("jpeg") || ext.equals("png") || ext.equals("webp")
				|| ext.equals("gif"))) {
			ext = "png";
		}

		String savedName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
		File savedFile = new File(dir, savedName);
		image.transferTo(savedFile);

		String url = request.getContextPath() + "/board/file/viewImage.do" + "?boardType=" + boardType + "&yyyy=" + yyyy
				+ "&mm=" + mm + "&name=" + savedName;

		System.out.println("[uploadImage] boardUploadPath=" + boardUploadPath);
		System.out.println("[uploadImage] saveFile=" + savedFile.getAbsolutePath());

		res.put("ok", true);
		res.put("url", url);
		return res;
	}

	@RequestMapping("/viewImage.do")
	public void viewImage(@RequestParam("boardType") String boardType, @RequestParam("yyyy") String yyyy,
			@RequestParam("mm") String mm, @RequestParam("name") String name, HttpServletResponse response)
			throws Exception {

		// 간단한 보안 필터(경로 탈출 방지)
		if (boardType == null)
			boardType = "common";
		boardType = boardType.replaceAll("[^a-zA-Z0-9_-]", "");
		yyyy = (yyyy == null) ? "" : yyyy.replaceAll("[^0-9]", "");
		mm = (mm == null) ? "" : mm.replaceAll("[^0-9]", "");
		name = (name == null) ? "" : name.replaceAll("[^a-zA-Z0-9._-]", "");

		File file = new File(boardUploadPath,
				boardType + File.separator + yyyy + File.separator + mm + File.separator + name);

		if (!file.exists()) {
			response.setStatus(404);
			return;
		}

		// content-type 지정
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

		// 캐시(원하면 제거 가능)
		response.setHeader("Cache-Control", "public, max-age=31536000");

		java.io.BufferedInputStream in = null;
		java.io.BufferedOutputStream out = null;
		try {
			in = new java.io.BufferedInputStream(new java.io.FileInputStream(file));
			out = new java.io.BufferedOutputStream(response.getOutputStream());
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

	@RequestMapping("/download.do")
	public void download(@RequestParam("token") String token, HttpServletRequest request, HttpServletResponse response)
			throws Exception {

		BoardFileVO f = boardService.selectFileByToken(token);
		// 1) DB에 없음/삭제됨
		if (f == null || "Y".equals(f.getDelYn())) {
			forwardFileNotFound("요청하신 파일을 찾을 수 없습니다. (만료되었거나 삭제되었습니다.)", request, response);
			return;
		}

		// 2) 실제 파일 없음
		File file = new File(f.getSavePath(), f.getSaveFileName());
		if (!file.exists() || !file.isFile()) {
			forwardFileNotFound("파일이 서버에서 삭제되었거나 이동되었습니다. 관리자에게 문의해주세요.", request, response);
			return;
		}

		String orig = f.getOrigFileName();
		if (orig == null)
			orig = "download";

		String encoded = URLEncoder.encode(orig, "UTF-8").replaceAll("\\+", "%20");

		response.setContentType("application/octet-stream");
		response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encoded);
		response.setHeader("Content-Length", String.valueOf(file.length()));

		try (java.io.BufferedInputStream in = new java.io.BufferedInputStream(new java.io.FileInputStream(file));
				java.io.BufferedOutputStream out = new java.io.BufferedOutputStream(response.getOutputStream())) {
			byte[] buf = new byte[8192];
			int len;
			while ((len = in.read(buf)) != -1)
				out.write(buf, 0, len);
			out.flush();
		}
	}

	/** 파일 없음 안내 페이지로 forward */
	private void forwardFileNotFound(String msg, HttpServletRequest request, HttpServletResponse response)
			throws Exception {
		// 이미 뭔가 쓰기 시작했다면 안전하게 reset
		if (response.isCommitted())
			return;

		// 상태 코드는 404로 유지(SEO/의미상)
		response.reset();
		response.setStatus(HttpServletResponse.SC_NOT_FOUND);

		request.setAttribute("msg", msg);

		// JSP로 서버 내부 forward (URL은 그대로지만 화면은 안내페이지)
		request.getRequestDispatcher("/WEB-INF/jsp/board/fileNotFound.jsp").forward(request, response);
	}
}
