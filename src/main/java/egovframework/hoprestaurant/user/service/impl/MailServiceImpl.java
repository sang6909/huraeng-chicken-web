
package egovframework.hoprestaurant.user.service.impl;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Resource;
import javax.mail.internet.MimeMessage;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import egovframework.hoprestaurant.mapper.MailSendLogMapper;
import egovframework.hoprestaurant.user.service.CryptoUtil;
import egovframework.hoprestaurant.user.service.MailService;
import egovframework.hoprestaurant.user.service.UserService;
import egovframework.hoprestaurant.user.util.VerifyUtil;
import egovframework.hoprestaurant.vo.BoardPostVO;
import org.springframework.beans.factory.annotation.Value;

@Service("mailService")
public class MailServiceImpl implements MailService {

  @Resource(name="mailSender")
  private JavaMailSender mailSender;

  @Resource(name="mailFrom")
  private String from;
  
  @Resource(name="userService")
  private UserService userService;

  @Resource(name="mailSendLogMapper")
  private MailSendLogMapper mailSendLogMapper;
  
  @Value("${Globals.BaseUrl:https://hurank.kr}")
  private String baseUrl;
  
  @Value("${mail.admin:huraengk.shop@gmail.com}")
  private String adminEmail;
  
  private String cleanBaseUrl() {
	    if (baseUrl == null || baseUrl.trim().isEmpty()) return "https://hurank.kr";
	    return baseUrl.trim().replaceAll("/+$", "");
	}

  @Override
  public void sendVerifyEmail(String toEmail, String verifyLink) throws Exception {
    MimeMessage msg = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(msg, "UTF-8");

    helper.setFrom(from);
    helper.setTo(toEmail);
    helper.setSubject("[HOP] 이메일 인증을 완료해주세요");

    String html =
      "<div style='margin:0;padding:0;background:#f6f6f4'>" +
        "<div style='max-width:520px;margin:0 auto;padding:24px'>" +

          "<div style='background:#ffffff;border:1px solid #eee;border-radius:14px;" +
               "box-shadow:0 12px 34px rgba(0,0,0,.08);overflow:hidden'>" +

            "<div style='background:linear-gradient(90deg,#ff3b3b,#e60000);padding:18px 20px;color:#fff'>" +
              "<div style='font-size:16px;font-weight:800;letter-spacing:-.2px'>후랭크치킨(HOP)</div>" +
              "<div style='font-size:12px;opacity:.9;margin-top:4px'>이메일 인증 안내</div>" +
            "</div>" +

            "<div style='padding:22px 20px;color:#2b2b2b;line-height:1.6;font-family:Arial,sans-serif'>" +
              "<h3 style='margin:0 0 10px;font-size:18px;letter-spacing:-.2px'>이메일 인증을 완료해주세요</h3>" +
              "<p style='margin:0 0 14px;font-size:14px;color:#555'>" +
                "아래 버튼을 클릭하면 이메일 인증이 완료됩니다." +
              "</p>" +

              "<p style='margin:18px 0'>" +
                "<a href='" + verifyLink + "' " +
                   "style='display:inline-block;padding:12px 16px;background:#111;color:#fff;" +
                          "text-decoration:none;border-radius:10px;font-weight:800'>" +
                  "이메일 인증하기" +
                "</a>" +
              "</p>" +

              "<p style='margin:14px 0 0;font-size:12px;color:#777'>" +
                "버튼이 동작하지 않으면 아래 주소를 복사해 브라우저에 붙여넣기 하세요.<br/>" +
                "<span style='word-break:break-all;color:#555'>" + verifyLink + "</span>" +
              "</p>" +
            "</div>" +

            "<div style='padding:14px 20px;border-top:1px solid #eee;font-size:12px;color:#888;background:#fafafa'>" +
              "© 2027 Huraengk. All rights reserved." +
            "</div>" +

          "</div>" +
        "</div>" +
      "</div>";

    helper.setText(html, true);
    mailSender.send(msg);
  }
  
  @Override
  public void sendResetPasswordMail(String toEmail, String resetLink) throws Exception {
    MimeMessage msg = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(msg, "UTF-8");

    helper.setFrom(from);
    helper.setTo(toEmail);
    helper.setSubject("[HOP] 비밀번호 재설정 안내");

    String html =
      "<div style='margin:0;padding:0;background:#f6f6f4'>" +
        "<div style='max-width:520px;margin:0 auto;padding:24px'>" +

          // 카드
          "<div style='background:#ffffff;border:1px solid #eee;border-radius:14px;" +
               "box-shadow:0 12px 34px rgba(0,0,0,.08);overflow:hidden'>" +

            // 헤더 바
            "<div style='background:linear-gradient(90deg,#ff3b3b,#e60000);padding:18px 20px;color:#fff'>" +
              "<div style='font-size:16px;font-weight:800;letter-spacing:-.2px'>후랭크치킨(HOP)</div>" +
              "<div style='font-size:12px;opacity:.9;margin-top:4px'>비밀번호 재설정 안내</div>" +
            "</div>" +

            // 본문
            "<div style='padding:22px 20px;color:#2b2b2b;line-height:1.6;font-family:Arial,sans-serif'>" +
              "<h3 style='margin:0 0 10px;font-size:18px;letter-spacing:-.2px'>비밀번호를 재설정해주세요</h3>" +
              "<p style='margin:0 0 14px;font-size:14px;color:#555'>" +
                "아래 버튼을 클릭하여 새 비밀번호를 설정할 수 있습니다." +
              "</p>" +

              // 버튼
              "<p style='margin:18px 0'>" +
                "<a href='" + resetLink + "' " +
                   "style='display:inline-block;padding:12px 16px;background:#111;color:#fff;" +
                          "text-decoration:none;border-radius:10px;font-weight:800'>" +
                  "비밀번호 재설정하기" +
                "</a>" +
              "</p>" +

              // 안내 박스
              "<div style='margin-top:16px;padding:12px 12px;background:#f4f6f8;border:1px solid #e6e6e6;" +
                          "border-radius:10px;font-size:13px;color:#555'>" +
                "<div style='font-weight:800;margin-bottom:6px;color:#333'>안내</div>" +
                "<ul style='margin:0;padding-left:18px'>" +
                  "<li>이 링크는 일정 시간이 지나면 만료됩니다.</li>" +
                  "<li>본인이 요청하지 않았다면 이 메일을 무시해도 됩니다.</li>" +
                "</ul>" +
              "</div>" +

              // 복사 링크
              "<p style='margin:14px 0 0;font-size:12px;color:#777'>" +
                "버튼이 동작하지 않으면 아래 주소를 복사해 브라우저에 붙여넣기 하세요.<br/>" +
                "<span style='word-break:break-all;color:#555'>" + resetLink + "</span>" +
              "</p>" +
            "</div>" +

            // 푸터
            "<div style='padding:14px 20px;border-top:1px solid #eee;font-size:12px;color:#888;background:#fafafa'>" +
              "© 2027 Huraengk. All rights reserved." +
            "</div>" +

          "</div>" +
        "</div>" +
      "</div>";

    helper.setText(html, true);
    mailSender.send(msg);
  }
  
  @Override
  public void sendFindIdEmail(String toEmail, String maskedUserId) throws Exception {
    MimeMessage msg = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(msg, "UTF-8");

    helper.setFrom(from);
    helper.setTo(toEmail);
    helper.setSubject("[HOP] 아이디 안내");

    String html =
      "<div style='margin:0;padding:0;background:#f6f6f4'>" +
        "<div style='max-width:520px;margin:0 auto;padding:24px'>" +

          // 카드
          "<div style='background:#ffffff;border:1px solid #eee;border-radius:14px;" +
               "box-shadow:0 12px 34px rgba(0,0,0,.08);overflow:hidden'>" +

            // 헤더 바 (비번재설정과 톤 맞춤)
            "<div style='background:linear-gradient(90deg,#ff3b3b,#e60000);padding:18px 20px;color:#fff'>" +
              "<div style='font-size:16px;font-weight:800;letter-spacing:-.2px'>후랭크치킨(HOP)</div>" +
              "<div style='font-size:12px;opacity:.9;margin-top:4px'>아이디 안내</div>" +
            "</div>" +

            // 본문
            "<div style='padding:22px 20px;color:#2b2b2b;line-height:1.6;font-family:Arial,sans-serif'>" +
              "<h3 style='margin:0 0 10px;font-size:18px;letter-spacing:-.2px'>아이디를 확인해주세요</h3>" +
              "<p style='margin:0 0 14px;font-size:14px;color:#555'>" +
                "요청하신 계정의 아이디는 아래와 같습니다." +
              "</p>" +

              // 아이디 박스(강조)
              "<div style='margin:14px 0;padding:14px 14px;background:#f4f6f8;border:1px solid #e6e6e6;" +
                          "border-radius:12px;text-align:center'>" +
                "<div style='font-size:12px;color:#666;margin-bottom:6px'>마스킹된 아이디</div>" +
                "<div style='font-size:20px;font-weight:900;letter-spacing:.6px;color:#111'>" +
                  maskedUserId +
                "</div>" +
              "</div>" +

              // 로그인 버튼 (선택: 사이트 URL 있으면 넣고, 없으면 제거해도 됨)
              "<p style='margin:18px 0'>" +
                "<a href='" + "#LOGIN_LINK#" + "' " +
                   "style='display:inline-block;padding:12px 16px;background:#111;color:#fff;" +
                          "text-decoration:none;border-radius:10px;font-weight:800'>" +
                  "로그인하러 가기" +
                "</a>" +
              "</p>" +

              // 안내 박스
              "<div style='margin-top:16px;padding:12px 12px;background:#fff7f7;border:1px solid #ffd0d0;" +
                          "border-radius:10px;font-size:13px;color:#555'>" +
                "<div style='font-weight:800;margin-bottom:6px;color:#b00000'>안내</div>" +
                "<ul style='margin:0;padding-left:18px'>" +
                  "<li>보안을 위해 아이디를 일부 마스킹하여 안내드립니다.</li>" +
                  "<li>아이디가 기억나지 않으면 이메일 앞부분/뒷부분을 참고해 로그인 시도해보세요.</li>" +
                  "<li>본인이 요청하지 않았다면 이 메일을 무시하셔도 됩니다.</li>" +
                "</ul>" +
              "</div>" +

            "</div>" +

            // 푸터
            "<div style='padding:14px 20px;border-top:1px solid #eee;font-size:12px;color:#888;background:#fafafa'>" +
              "© 2027 Huraengk. All rights reserved." +
            "</div>" +

          "</div>" +
        "</div>" +
      "</div>";

    // 로그인 링크 치환(프로젝트에 맞게 baseUrl 있으면 그걸 넣는게 베스트)
    // baseUrl이 없으면 아래처럼 그냥 로그인 경로만 상대경로로 넣지 말고, 서비스에서 절대URL 만들어서 넘기는 걸 추천.
    html = html.replace("#LOGIN_LINK#", cleanBaseUrl() + "/user/loginView.do");

    helper.setText(html, true);
    mailSender.send(msg);
  }
  
  @Override
  public void sendQnaCreatedToAdmin(BoardPostVO vo) throws Exception {
    MimeMessage msg = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(msg, "UTF-8");

    helper.setFrom(from);
    helper.setTo(adminEmail);
    helper.setSubject("[HOP] 새 문의 접수 (#" + vo.getPostId() + ")");

    String detailLink = cleanBaseUrl()+ "/board/qna/detail.do?postId=" + vo.getPostId();

    String title = (vo.getSecretYn() != null && "Y".equals(vo.getSecretYn()))
        ? "비공개 문의"
        : (vo.getTitle() == null ? "(제목없음)" : vo.getTitle());

    String html =
      "<div style='margin:0;padding:0;background:#f6f6f4'>" +
        "<div style='max-width:560px;margin:0 auto;padding:24px'>" +
          "<div style='background:#fff;border:1px solid #eee;border-radius:14px;" +
               "box-shadow:0 12px 34px rgba(0,0,0,.08);overflow:hidden'>" +

            "<div style='background:#111;padding:18px 20px;color:#fff'>" +
              "<div style='font-size:16px;font-weight:800'>후랭크치킨(HOP)</div>" +
              "<div style='font-size:12px;opacity:.9;margin-top:4px'>새 문의 접수</div>" +
            "</div>" +

            "<div style='padding:20px;color:#2b2b2b;line-height:1.6;font-family:Arial,sans-serif'>" +
              "<p style='margin:0 0 10px;font-size:14px;color:#555'>새 Q&amp;A 문의가 접수되었습니다.</p>" +

              "<div style='margin:14px 0;padding:14px;background:#f4f6f8;border:1px solid #e6e6e6;border-radius:12px'>" +
                "<div style='font-size:12px;color:#666;margin-bottom:6px'>문의번호</div>" +
                "<div style='font-size:20px;font-weight:900;color:#111'>#" + vo.getPostId() + "</div>" +
                "<div style='margin-top:10px;font-size:12px;color:#666'>제목: <b style='color:#111'>" + escapeHtml(title) + "</b></div>" +
                "<div style='margin-top:6px;font-size:12px;color:#666'>상태: 답변대기</div>" +
              "</div>" +

              "<p style='margin:14px 0'>" +
                "<a href='" + detailLink + "' style='display:inline-block;padding:12px 16px;background:#111;color:#fff;" +
                   "text-decoration:none;border-radius:10px;font-weight:800'>문의 확인하기</a>" +
              "</p>" +

            "</div>" +

            "<div style='padding:14px 20px;border-top:1px solid #eee;font-size:12px;color:#888;background:#fafafa'>" +
              "© 2027 Huraengk. All rights reserved." +
            "</div>" +

          "</div>" +
        "</div>" +
      "</div>";

    helper.setText(html, true);
    mailSender.send(msg);
  }

  /** 간단 HTML escape (JSP/스프링 유틸로 대체 가능) */
  private String escapeHtml(String s){
    if(s == null) return "";
    return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
            .replace("\"","&quot;").replace("'","&#39;");
  }
  @Override
  public void sendQnaAnsweredToMember(String toEmail, BoardPostVO post, String answerContent) throws Exception {
    MimeMessage msg = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(msg, "UTF-8");

    helper.setFrom(from);
    helper.setTo(toEmail);
    helper.setSubject("[HOP] 문의 답변이 등록되었습니다 (#" + post.getPostId() + ")");

    String detailLink = cleanBaseUrl() + "/board/qna/detail.do?postId=" + post.getPostId();

    String safeTitle = post.getTitle() == null ? "(제목없음)" : escapeHtml(post.getTitle());
    String safeAns   = answerContent == null ? "" : escapeHtml(answerContent).replace("\n","<br/>");

    String html =
      "<div style='margin:0;padding:0;background:#f6f6f4'>" +
        "<div style='max-width:560px;margin:0 auto;padding:24px'>" +
          "<div style='background:#fff;border:1px solid #eee;border-radius:14px;" +
               "box-shadow:0 12px 34px rgba(0,0,0,.08);overflow:hidden'>" +

            "<div style='background:#111;padding:18px 20px;color:#fff'>" +
              "<div style='font-size:16px;font-weight:800'>후랭크치킨(HOP)</div>" +
              "<div style='font-size:12px;opacity:.9;margin-top:4px'>문의 답변 안내</div>" +
            "</div>" +

            "<div style='padding:20px;color:#2b2b2b;line-height:1.6;font-family:Arial,sans-serif'>" +
              "<p style='margin:0 0 10px;font-size:14px;color:#555'>문의하신 내용에 답변이 등록되었습니다.</p>" +

              "<div style='margin:14px 0;padding:14px;background:#f4f6f8;border:1px solid #e6e6e6;border-radius:12px'>" +
                "<div style='font-size:12px;color:#666;margin-bottom:6px'>문의번호</div>" +
                "<div style='font-size:20px;font-weight:900;color:#111'>#" + post.getPostId() + "</div>" +
                "<div style='margin-top:10px;font-size:12px;color:#666'>제목: <b style='color:#111'>" + safeTitle + "</b></div>" +
              "</div>" +

              "<div style='margin:14px 0;padding:14px;border:1px solid #eee;border-radius:12px;background:#fff'>" +
                "<div style='font-weight:800;margin-bottom:8px'>답변 내용</div>" +
                "<div style='font-size:14px;color:#333;line-height:1.7'>" + safeAns + "</div>" +
              "</div>" +

              "<p style='margin:14px 0'>" +
                "<a href='" + detailLink + "' style='display:inline-block;padding:12px 16px;background:#111;color:#fff;" +
                   "text-decoration:none;border-radius:10px;font-weight:800'>문의 확인하기</a>" +
              "</p>" +
            "</div>" +

            "<div style='padding:14px 20px;border-top:1px solid #eee;font-size:12px;color:#888;background:#fafafa'>" +
              "© 2027 Huraengk. All rights reserved." +
            "</div>" +

          "</div>" +
        "</div>" +
      "</div>";

    helper.setText(html, true);
    mailSender.send(msg);
  }
  
  @Override
  public void sendQnaCreatedToAdminWithLog(BoardPostVO vo, String ipAddr) {

    try {
      // 1. 실제 메일 발송 (기존 코드)
      sendQnaCreatedToAdmin(vo);

      // 2. 관리자 emailHash (VerifyUtil 사용)
      String emailHash = VerifyUtil.sha256Hex(
          VerifyUtil.normalizeEmail(adminEmail)
      );

      // 3. 로그
      Map<String,Object> p = new HashMap<>();
      p.put("emailHash", emailHash);
      p.put("ipAddr", ipAddr);

      mailSendLogMapper.insertQnaNewMailLog(p);

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  // ===============================
  // 2) QNA 답변 → 회원 메일 + 로그
  // ===============================
  @Override
  public void sendQnaAnsweredToMemberWithLog(
      String userId, BoardPostVO post, String answerContent, String ipAddr) {

    try {
      // 1. 이메일 조회
      String toEmail = userService.selectEmailByUserId(userId);
      if (toEmail == null) return;

      // 2. 해시는 DB 값 그대로
      String emailHash = userService.selectEmailHashByUserId(userId);
      if (emailHash == null) return;

      // 3. 메일 발송
      sendQnaAnsweredToMember(toEmail, post, answerContent);

      // 4. 로그
      Map<String,Object> p = new HashMap<>();
      p.put("emailHash", emailHash);
      p.put("ipAddr", ipAddr);

      mailSendLogMapper.insertQnaAnswerMailLog(p);

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

 
}
