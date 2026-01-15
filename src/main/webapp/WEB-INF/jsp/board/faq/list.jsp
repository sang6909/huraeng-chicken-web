<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<section class="hr-board">
  <div class="wrap">

    <div class="board-head">
      <div class="kicker">FAQ</div>
      <h2 class="h2">자주 묻는 질문</h2>
      <p class="p">자주 문의주시는 내용을 정리했습니다.</p>
    </div>

    <c:if test="${isAdmin}">
      <div class="post-foot" style="justify-content:flex-end; margin-bottom:10px;">
        <a class="btn" href="<c:url value='/board/faq/write.do'/>">FAQ 등록</a>
      </div>
    </c:if>

    <c:if test="${empty faqList}">
      <div class="board-alert">
        <div class="board-alert__title">안내</div>
        <div class="board-alert__desc">등록된 FAQ가 없습니다.</div>
      </div>
    </c:if>

    <c:if test="${not empty faqList}">
      <div class="board-card" style="padding:8px 0;">
        <c:forEach var="f" items="${faqList}">
          <div class="faq-item" style="border-top:1px solid rgba(0,0,0,.06);">
            <button type="button" class="faq-q"
                    style="width:100%; text-align:left; background:none; border:0; padding:14px 16px; cursor:pointer;">
              <b style="margin-right:8px;">Q.</b> <c:out value="${f.title}"/>
            </button>

            <div class="faq-a" style="display:none; padding:0 16px 16px 16px;">
              <div style="white-space:pre-wrap; line-height:1.7;">
                <c:out value="${f.content}"/>
              </div>

              <c:if test="${isAdmin}">
                <div class="post-foot" style="padding:0; margin-top:10px; justify-content:flex-end;">
                  <a class="btn btn--ghost"
                     href="<c:url value='/board/faq/edit.do'><c:param name='postId' value='${f.postId}'/></c:url>">
                    수정
                  </a>

                  <form method="post" action="<c:url value='/board/faq/delete.do'/>" style="display:inline;">
                    <input type="hidden" name="postId" value="${f.postId}" />
                    <button type="submit" class="btn btn--danger" onclick="return confirm('삭제할까요?');">
                      삭제
                    </button>
                  </form>
                </div>
              </c:if>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:if>

  </div>
</section>

<script>
  (function(){
    var qs = document.querySelectorAll(".faq-q");
    for (var i=0; i<qs.length; i++){
      qs[i].addEventListener("click", function(){
        var a = this.parentNode.querySelector(".faq-a");
        if(!a) return;
        a.style.display = (a.style.display === "none" || a.style.display === "") ? "block" : "none";
      });
    }
  })();
</script>
