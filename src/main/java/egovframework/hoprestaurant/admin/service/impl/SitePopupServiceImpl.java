package egovframework.hoprestaurant.admin.service.impl;

import java.io.File;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import javax.annotation.Resource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import egovframework.hoprestaurant.admin.service.SitePopupService;
import egovframework.hoprestaurant.common.util.Utils;
import egovframework.hoprestaurant.mapper.SitePopupMapper;
import egovframework.hoprestaurant.vo.SitePopupVO;

@Service("sitePopupService")
public class SitePopupServiceImpl implements SitePopupService {

	private static final long MAX_FILE_SIZE = 5L * 1024L * 1024L; // 5MB

	@Resource(name = "sitePopupMapper")
	private SitePopupMapper sitePopupMapper;

	// 메뉴 이미지와 동일 스토리지/출력 엔드포인트 재사용 (globals.properties 추가 설정 불필요)
	@Value("${Globals.MenuUploadPath}")
	private String uploadPath;

	@Value("${Globals.MenuUploadUrl}")
	private String webPrefix;

	@Override
	public List<SitePopupVO> selectLivePopupList() throws Exception {
		List<SitePopupVO> list = sitePopupMapper.selectLivePopupList();
		if (list != null) {
			for (SitePopupVO vo : list) {
				vo.setImgViewUrl(Utils.buildMenuImageUrl(vo.getImgPath()));
			}
		}
		return list;
	}

	@Override
	public List<SitePopupVO> selectPopupList() throws Exception {
		List<SitePopupVO> list = sitePopupMapper.selectPopupList();
		if (list != null) {
			for (SitePopupVO vo : list) {
				vo.setImgViewUrl(Utils.buildMenuImageUrl(vo.getImgPath()));
			}
		}
		return list;
	}

	@Override
	public SitePopupVO selectPopupById(Long popupId) throws Exception {
		SitePopupVO vo = sitePopupMapper.selectPopupById(popupId);
		if (vo != null) {
			vo.setImgViewUrl(Utils.buildMenuImageUrl(vo.getImgPath()));
		}
		return vo;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void savePopupWithImage(SitePopupVO vo, String adminId, MultipartFile popupImage) throws Exception {
		boolean isNew = (vo.getPopupId() == null);

		// 1) 기본 입력값 정제 및 검증
		String title = trim(vo.getTitle());
		if (title.isEmpty()) {
			throw new IllegalArgumentException("팝업 제목을 입력해주세요.");
		}
		vo.setTitle(title);

		String badge = trim(vo.getBadgeText());
		vo.setBadgeText(badge.isEmpty() ? null : badge);

		String safeLink = normalizeLinkUrl(vo.getLinkUrl());
		vo.setLinkUrl(safeLink);

		String target = "BLANK".equalsIgnoreCase(trim(vo.getLinkTarget())) ? "BLANK" : "SELF";
		vo.setLinkTarget(safeLink == null ? "SELF" : target);

		String startAt = trim(vo.getStartAt());
		String endAt = trim(vo.getEndAt());
		if (!startAt.isEmpty() && !startAt.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
			throw new IllegalArgumentException("시작일 형식이 올바르지 않습니다.");
		}
		if (!endAt.isEmpty() && !endAt.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
			throw new IllegalArgumentException("종료일 형식이 올바르지 않습니다.");
		}
		if (!startAt.isEmpty() && !endAt.isEmpty() && startAt.compareTo(endAt) > 0) {
			throw new IllegalArgumentException("시작일이 종료일보다 늦을 수 없습니다.");
		}
		vo.setStartAt(startAt.isEmpty() ? null : startAt);
		vo.setEndAt(endAt.isEmpty() ? null : endAt);

		if (vo.getSortNo() == null) {
			vo.setSortNo(0);
		}
		vo.setActiveYn("N".equalsIgnoreCase(trim(vo.getActiveYn())) ? "N" : "Y");
		vo.setRegAdminId(adminId);
		vo.setUpdAdminId(adminId);

		// 2) 수정 시 기존 데이터 확인
		String oldImgPath = null;
		String oldOrigName = null;
		if (!isNew) {
			SitePopupVO old = sitePopupMapper.selectPopupById(vo.getPopupId());
			if (old == null) {
				throw new IllegalArgumentException("존재하지 않거나 삭제된 팝업입니다.");
			}
			oldImgPath = old.getImgPath();
			oldOrigName = old.getOrigFileName();
		}

		// 3) 이미지 업로드 처리
		boolean hasNewFile = (popupImage != null && !popupImage.isEmpty());
		if (isNew && !hasNewFile) {
			throw new IllegalArgumentException("팝업 이미지를 등록해주세요.");
		}

		if (hasNewFile) {
			if (popupImage.getSize() > MAX_FILE_SIZE) {
				throw new IllegalArgumentException("이미지는 5MB 이하만 업로드할 수 있습니다.");
			}

			String cleanOrigName = sanitizeFileName(popupImage.getOriginalFilename());
			String ext = getExtLower(cleanOrigName);
			if (!isAllowedImageExt(ext)) {
				throw new IllegalArgumentException("jpg, jpeg, png, webp 이미지 파일만 업로드 가능합니다.");
			}
			if (!isValidImageSignature(popupImage, ext)) {
				throw new IllegalArgumentException("정상적인 이미지 파일이 아닙니다.");
			}

			String subDir = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
			File dir = new File(uploadPath, subDir);
			if (!dir.exists()) {
				dir.mkdirs();
			}

			String saveName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
			File saveFile = new File(dir, saveName);
			popupImage.transferTo(saveFile);

			String webPath = normalizePrefix(webPrefix) + "/" + subDir + "/" + saveName;
			vo.setImgPath(webPath);
			vo.setOrigFileName(cleanOrigName);

			// 새 파일 저장 성공 후 기존 파일 정리
			if (oldImgPath != null && !oldImgPath.isEmpty()) {
				deletePhysicalFileByWebPath(oldImgPath);
			}
		} else {
			vo.setImgPath(oldImgPath);
			vo.setOrigFileName(oldOrigName);
		}

		// 4) DB 저장
		if (isNew) {
			sitePopupMapper.insertPopup(vo);
		} else {
			sitePopupMapper.updatePopup(vo);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String toggleActiveYn(Long popupId, String adminId) throws Exception {
		SitePopupVO cur = sitePopupMapper.selectPopupById(popupId);
		if (cur == null) {
			throw new IllegalArgumentException("존재하지 않는 팝업입니다.");
		}
		String next = "Y".equals(cur.getActiveYn()) ? "N" : "Y";
		sitePopupMapper.updateActiveYn(popupId, next, adminId);
		return next;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deletePopup(Long popupId, String adminId) throws Exception {
		sitePopupMapper.deletePopup(popupId, adminId);
	}

	private String trim(String s) {
		return s == null ? "" : s.trim();
	}

	private String normalizeLinkUrl(String raw) {
		String url = trim(raw);
		if (url.isEmpty()) return null;

		String lower = url.toLowerCase();
		if (lower.startsWith("javascript:") || lower.startsWith("data:") || lower.startsWith("vbscript:")) {
			throw new IllegalArgumentException("허용되지 않는 링크 형식입니다.");
		}
		if (url.startsWith("//") || url.indexOf('\\') != -1) {
		    throw new IllegalArgumentException("허용되지 않는 링크 형식입니다.");
		}
		// 내부 경로(/menu/list.do 등)는 그대로 허용
		if (url.startsWith("/")) {
			return url;
		}
		if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
			url = "https://" + url;
		}
		return url;
	}

	private String sanitizeFileName(String name) {
		if (name == null) return "image";
		String base = name.replace("\\", "/");
		int slash = base.lastIndexOf('/');
		if (slash >= 0) base = base.substring(slash + 1);
		if (base.length() > 200) base = base.substring(base.length() - 200);
		return base;
	}

	private String getExtLower(String filename) {
		if (filename == null) return "";
		int idx = filename.lastIndexOf('.');
		if (idx < 0) return "";
		return filename.substring(idx + 1).toLowerCase();
	}

	private boolean isAllowedImageExt(String ext) {
		return "jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext) || "webp".equals(ext);
	}

	/** 파일 매직바이트 검증 (확장자 변조 차단) */
	private boolean isValidImageSignature(MultipartFile file, String ext) {
		try (InputStream is = file.getInputStream()) {
			byte[] h = new byte[12];
			int read = is.read(h);
			if (read < 4) return false;

			if ("jpg".equals(ext) || "jpeg".equals(ext)) {
				return (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF;
			}
			if ("png".equals(ext)) {
				return (h[0] & 0xFF) == 0x89 && h[1] == 0x50 && h[2] == 0x4E && h[3] == 0x47;
			}
			if ("webp".equals(ext)) {
				return read >= 12
					&& h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
					&& h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P';
			}
			return false;
		} catch (Exception e) {
			return false;
		}
	}

	private String normalizePrefix(String p) {
		if (p == null || p.isEmpty()) return "";
		return p.endsWith("/") ? p.substring(0, p.length() - 1) : p;
	}

	private void deletePhysicalFileByWebPath(String webPath) {
		try {
			String prefix = normalizePrefix(webPrefix);
			if (webPath == null || !webPath.startsWith(prefix + "/")) return;

			String relative = webPath.substring(prefix.length() + 1);
			File baseDir = new File(uploadPath).getCanonicalFile();
			File target = new File(baseDir, relative).getCanonicalFile();

			// 경로 이탈(Path Traversal) 방지
			if (!target.getPath().startsWith(baseDir.getPath() + File.separator)) return;
			if (target.exists() && target.isFile()) {
				target.delete();
			}
		} catch (Exception e) {
			// 기존 파일 삭제 실패는 DB 트랜잭션 실패로 전파하지 않음
		}
	}
}