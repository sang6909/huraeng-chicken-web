	<%@ page contentType="text/html; charset=UTF-8" %>
	<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
	
	<div class="page-join">
	  <div class="hr-content">
	    <div class="join-wrap">
	      <h2>회원가입 약관 동의</h2>
	
	      <form class="join-form" method="post" action="<c:url value='/user/joinAgree.do'/>">
	        <c:if test="${not empty errorMsg}">
	          <div class="error-msg"><c:out value="${errorMsg}"/></div>
	        </c:if>
	
	        <small>필수 약관 내용을 확인한 뒤 동의하실 수 있습니다.</small>
	        <div class="agree-hint">※ ‘내용 보기’를 눌러 끝까지 스크롤하면 체크박스가 활성화됩니다.</div>
	
	        <div class="agree-list">
	
	          <!-- 이용약관 -->
	          <div class="agree-row" data-agree="terms">
	            <div class="agree-row__top">
	              <label class="agree-item">
	                <input type="checkbox" class="agree-chk" name="agreeTerms" value="Y" disabled>
	                <span><b>이용약관</b>에 동의합니다. (필수)</span>
	              </label>
	
	              <button type="button" class="agree-toggle" data-target="#agreeTermsBox"
	                      aria-expanded="false">내용 보기</button>
	            </div>
	
	            <div id="agreeTermsBox" class="agree-box" hidden>
	              <div class="agree-box__inner">
	                <div class="agree-scroll js-agree-scroll">
	                  <h4>이용약관</h4>
	
	                  <h5>제1조(목적)</h5>
	                  <p>
	                    본 약관은 후랭크치킨(이하 “회사”)이 제공하는 웹사이트 서비스(이하 “서비스”)의 이용과 관련하여
	                    회사와 이용자 간의 권리, 의무 및 책임사항 등을 규정함을 목적으로 합니다.
	                  </p>
	
	                  <h5>제2조(정의)</h5>
	                  <ol>
	                    <li>“서비스”란 회사가 웹사이트를 통해 제공하는 메뉴/공지/문의(Q&A) 등 일체의 정보 제공 및 이용 기능을 말합니다.</li>
	                    <li>“이용자”란 본 약관에 따라 회사가 제공하는 서비스를 이용하는 회원 및 비회원을 말합니다.</li>
	                    <li>“회원”이란 회사가 정한 절차에 따라 회원가입을 완료한 자를 말합니다.</li>
	                  </ol>
	
	                  <h5>제3조(약관의 효력 및 변경)</h5>
	                  <ol>
	                    <li>본 약관은 서비스 화면에 게시하거나 기타의 방법으로 공지함으로써 효력이 발생합니다.</li>
	                    <li>회사는 관련 법령을 위배하지 않는 범위에서 약관을 변경할 수 있으며, 변경 시 적용일자 및 변경사유를 명시하여 사전 공지합니다.</li>
	                  </ol>
	
	                  <h5>제4조(서비스 제공 및 변경)</h5>
	                  <ol>
	                    <li>회사는 이용자에게 서비스(메뉴 안내, 공지, 문의 접수 및 답변 등)를 제공합니다.</li>
	                    <li>회사는 운영상 또는 기술상 필요에 따라 제공하는 서비스의 전부 또는 일부를 변경할 수 있습니다.</li>
	                  </ol>
	
	                  <h5>제5조(회원가입)</h5>
	                  <ol>
	                    <li>이용자는 회사가 정한 가입 양식에 따라 정보를 입력하고 약관 및 개인정보 처리에 동의한 후 회원가입을 신청합니다.</li>
	                    <li>회사는 원칙적으로 회원가입 신청을 승낙하나, 허위 정보 기재 등 합리적인 사유가 있는 경우 승낙을 거부하거나 사후에 취소할 수 있습니다.</li>
	                  </ol>
	
	                  <h5>제6조(이용자의 의무)</h5>
	                  <ol>
	                    <li>이용자는 관계 법령 및 본 약관의 규정, 이용안내, 서비스와 관련한 공지사항 등을 준수하여야 합니다.</li>
	                    <li>이용자는 다음 각 호의 행위를 하여서는 안 됩니다.
	                      <ul>
	                        <li>허위 내용 작성, 타인의 정보 도용</li>
	                        <li>욕설/비방/차별/혐오 등 타인에게 불쾌감을 주는 행위</li>
	                        <li>광고성 게시물 등록, 스팸성 행위</li>
	                        <li>서비스 운영을 방해하는 행위</li>
	                      </ul>
	                    </li>
	                  </ol>
	
	                  <h5>제7조(게시물의 관리)</h5>
	                  <p>
	                    회사는 이용자가 등록한 게시물이 관련 법령 또는 운영정책에 위반된다고 판단되는 경우
	                    사전 통지 없이 삭제, 이동, 차단 등의 조치를 할 수 있습니다.
	                  </p>
	
	                  <h5>제8조(면책)</h5>
	                  <ol>
	                    <li>회사는 천재지변, 불가항력, 시스템 장애 등 회사의 합리적 통제 범위를 벗어난 사유로 서비스를 제공할 수 없는 경우 책임이 면제됩니다.</li>
	                    <li>회사는 이용자가 서비스에 게시한 정보의 정확성에 대해 보증하지 않습니다.</li>
	                  </ol>
	
	                  <h5>부칙</h5>
	                  <p>본 약관은 2026년 1월 11일부터 시행합니다.</p>
	                </div>
	
	                <div class="agree-scrollbar-hint js-scroll-hint">
	                  아래까지 스크롤하면 동의 체크가 가능합니다.
	                </div>
	              </div>
	            </div>
	          </div>
	
	          <!-- 개인정보 수집·이용 -->
	          <div class="agree-row" data-agree="privacy">
	            <div class="agree-row__top">
	              <label class="agree-item">
	                <input type="checkbox" class="agree-chk" name="agreePrivacy" value="Y" disabled>
	                <span><b>개인정보 수집·이용</b>에 동의합니다. (필수)</span>
	              </label>
	
	              <button type="button" class="agree-toggle" data-target="#agreePrivacyBox"
	                      aria-expanded="false">내용 보기</button>
	            </div>
	
	            <div id="agreePrivacyBox" class="agree-box" hidden>
	              <div class="agree-box__inner">
	                <div class="agree-scroll js-agree-scroll">
	                  <h4>개인정보 수집·이용 동의(필수)</h4>
	
	                  <h5>1. 개인정보의 수집 항목</h5>
	                  <ul>
	                    <li>회원가입: 아이디, 비밀번호, 이메일</li>
	                    <li>선택(입력 시): 연락처</li>
	                    <li>문의(Q&A) 이용 시: 이름(또는 닉네임), 이메일, 문의 내용</li>
	                  </ul>
	
	                  <h5>2. 개인정보의 수집·이용 목적</h5>
	                  <ul>
	                    <li>회원 식별 및 서비스 이용에 따른 본인 확인</li>
	                    <li>문의 접수 및 답변 처리, 고객 응대</li>
	                    <li>서비스 개선 및 운영 관리</li>
	                  </ul>
	
	                  <h5>3. 개인정보의 보유 및 이용 기간</h5>
	                  <p>
	                    원칙적으로 개인정보 수집 및 이용 목적이 달성되면 지체 없이 파기합니다.
	                    다만 관계 법령에 따라 보존이 필요한 경우에는 해당 법령에서 정한 기간 동안 보관할 수 있습니다.
	                  </p>
	
	                  <h5>4. 동의 거부 권리 및 불이익</h5>
	                  <p>
	                    이용자는 개인정보 수집·이용에 대한 동의를 거부할 권리가 있습니다.
	                    다만 필수 항목에 대한 동의를 거부할 경우 회원가입 및 서비스 이용이 제한될 수 있습니다.
	                  </p>
	
	                  <h5>5. 문의처</h5>
	                  <p>후랭크치킨 / 032-465-1910</p>
	
	                  <p style="margin-top:10px; color:#666;">시행일: 2026년 1월 11일</p>
	                </div>
	
	                <div class="agree-scrollbar-hint js-scroll-hint">
	                  아래까지 스크롤하면 동의 체크가 가능합니다.
	                </div>
	              </div>
	            </div>
	          </div>
	
	        </div>
	
	        <!-- ✅ disabled 제거: 눌렀을 때 안내가 뜨게 함 -->
	        <button type="submit" class="join-btn is-disabled" id="agreeSubmit" aria-disabled="true">
	          동의하고 가입하기
	        </button>
	
	        <div class="agree-foot">
	          <a href="<c:url value='/main.do'/>" class="agree-back">메인으로</a>
	          <a href="<c:url value='/user/loginView.do'/>" class="agree-back">로그인</a>
	        </div>
	
	      </form>
	    </div>
	  </div>
	</div>
	
	<script>
	(function(){
	  function qsa(sel, root){ return Array.prototype.slice.call((root||document).querySelectorAll(sel)); }
	  function qs(sel, root){ return (root||document).querySelector(sel); }
	
	  var submitBtn = qs('#agreeSubmit');
	  var form = qs('form.join-form');
	
	  function closeAll(){
	    qsa('.agree-box').forEach(function(box){ box.hidden = true; });
	    qsa('.agree-toggle').forEach(function(btn){
	      btn.setAttribute('aria-expanded', 'false');
	      btn.textContent = '내용 보기';
	    });
	  }
	
	  function getState(){
	    var chks = qsa('.agree-chk');
	    var anyDisabled = chks.some(function(chk){ return chk.disabled; });
	    var allChecked  = chks.every(function(chk){ return chk.checked; });
	    return { anyDisabled:anyDisabled, allChecked:allChecked };
	  }
	
	  function updateButtonUI(){
	    var s = getState();
	    var ok = (!s.anyDisabled && s.allChecked);
	
	    // disabled 속성은 쓰지 않음(무반응 방지). 대신 aria + class로만 표현
	    submitBtn.setAttribute('aria-disabled', ok ? 'false' : 'true');
	    if(ok) submitBtn.classList.remove('is-disabled');
	    else submitBtn.classList.add('is-disabled');
	  }
	
	  function validateOrAlert(){
	    var s = getState();
	    if(s.anyDisabled){
	      alert("필수 약관의 '내용 보기'를 눌러 끝까지 스크롤한 뒤 동의해주세요.");
	      return false;
	    }
	    if(!s.allChecked){
	      alert("필수 약관에 모두 동의해주세요.");
	      return false;
	    }
	    return true;
	  }
	
	  function enableIfScrolledToBottom(row){
	    var scroll = qs('.js-agree-scroll', row);
	    var chk = qs('.agree-chk', row);
	    var hint = qs('.js-scroll-hint', row);
	
	    if(!scroll || !chk) return;
	
	    function checkBottom(){
	      var nearBottom = (scroll.scrollTop + scroll.clientHeight) >= (scroll.scrollHeight - 2);
	      if(nearBottom && chk.disabled){
	        chk.disabled = false;
	        if(hint) hint.textContent = "이제 동의 체크가 가능합니다.";
	        updateButtonUI();
	      }
	    }
	
	    scroll.addEventListener('scroll', checkBottom);
	    setTimeout(checkBottom, 0);
	  }
	
	  // 토글 버튼
	  qsa('.agree-toggle').forEach(function(btn){
	    btn.addEventListener('click', function(){
	      var target = btn.getAttribute('data-target');
	      var box = qs(target);
	      if(!box) return;
	
	      var willOpen = box.hidden;
	      closeAll();
	
	      if(willOpen){
	        box.hidden = false;
	        btn.setAttribute('aria-expanded', 'true');
	        btn.textContent = '닫기';
	
	        var row = btn.closest('.agree-row');
	        if(row) enableIfScrolledToBottom(row);
	      }
	    });
	  });
	
	  // 체크 변경
	  qsa('.agree-chk').forEach(function(chk){
	    chk.addEventListener('change', updateButtonUI);
	  });
	
	  // ✅ iOS 포함: 제출 방어(캡처링 단계에서 먼저 잡음)
	  form.addEventListener('submit', function(e){
	    if(!validateOrAlert()){
	      e.preventDefault();
	      e.stopPropagation();
	      return false;
	    }
	  }, true);
	
	  // ✅ 버튼 클릭에서도 방어(submit이 막히기 전에 안내 띄우기)
	  submitBtn.addEventListener('click', function(e){
	    if(!validateOrAlert()){
	      e.preventDefault();
	      e.stopPropagation();
	      return false;
	    }
	  }, true);
	
	  updateButtonUI();
	})();
	</script>
	
	<style>
	/* ✅ 버튼이 비활성처럼 보이게만(클릭은 가능) */
	.join-btn.is-disabled{
	  opacity: .55;
	  filter: grayscale(20%);
	}
	</style>
