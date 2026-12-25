<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="isEdit" value="${not empty data and not empty data.menuId}"/>
<c:set var="isMarket" value="${data.marketPriceYn eq 'Y'}" />

<div class="admin-page">
  <div class="page-head">
    <h2><c:out value="${isEdit ? '메뉴 수정' : '메뉴 등록'}"/></h2>
    <a class="btn btn--ghost" href="<c:url value='/admin/menu/list.do'/>">목록</a>
  </div>

  <div class="admin-card">
    <form method="post" action="<c:url value='/admin/menu/save.do'/>" class="form" enctype="multipart/form-data">
      <c:if test="${isEdit}">
        <input type="hidden" name="menuId" value="${data.menuId}"/>
      </c:if>

      <label>카테고리</label>
      <select name="categoryId" required>
        <option value="">선택</option>
        <c:forEach var="c" items="${categoryList}">
          <option value="${c.categoryId}" <c:if test="${data.categoryId == c.categoryId}">selected</c:if>>
            <c:out value="${c.categoryName}"/>
          </option>
        </c:forEach>
      </select>

      <label>메뉴명</label>
      <input type="text" name="menuName" value="<c:out value='${data.menuName}'/>" required />

      <label>가격</label>
      <div style="display:flex; gap:10px; align-items:center; flex-wrap:wrap;">
        <input type="number"
               id="menuPrice"
               name="menuPrice"
               value="${empty data.menuPrice ? 0 : data.menuPrice}"
               min="0"
               style="flex:1; min-width:140px;"
               required />

        <label style="display:inline-flex; gap:6px; align-items:center; margin:0; cursor:pointer;">
          <input type="checkbox" id="marketPriceChk" <c:if test="${isMarket}">checked</c:if> />
          시가
        </label>

        <input type="text"
               id="priceText"
               name="priceText"
               value="<c:out value='${empty data.priceText ? "시가" : data.priceText}'/>"
               maxlength="30"
               placeholder="예: 시가(매장문의)"
               style="flex:1; min-width:180px;" />
      </div>

      <input type="hidden" id="marketPriceYn" name="marketPriceYn"
             value="${empty data.marketPriceYn ? 'N' : data.marketPriceYn}"/>

      <label>설명</label>
      <textarea name="menuDesc" rows="4"><c:out value="${data.menuDesc}"/></textarea>

      <!-- 메뉴 이미지 업로드 (1장) -->
      <label>메뉴 이미지</label>
      <div class="file-uploader">
        <input type="file"
               id="menuImage"
               name="menuImage"
               class="file-uploader__input"
               accept=".jpg,.jpeg,.png,.webp" />

        <div class="file-uploader__top">
          <label for="menuImage" class="file-uploader__btn">이미지 선택</label>
          <div class="file-uploader__hint">jpg/png/webp · 5MB 이하 · 1장</div>
        </div>

        <ul id="menuImageUi" class="file-uploader__list is-dropzone">
          <c:choose>
            <c:when test="${isEdit and not empty data.imgPath}">
              <li class="file-uploader__item js-oldmenuimg">
                <div class="file-uploader__left" style="gap:12px;">
                  <img src="<c:url value='${data.imgViewUrl}'/>"
                       alt="현재 이미지"
                       style="width:64px;height:64px;object-fit:cover;border-radius:12px;border:1px solid rgba(0,0,0,.08);" />
                  <div style="display:flex;flex-direction:column;gap:4px;">
                    <div class="file-uploader__name">현재 이미지</div>
                    <div class="file-uploader__meta"><c:out value="${data.imgPath}"/></div>
                  </div>
                </div>

                <button type="button"
                        class="file-uploader__remove js-menuimg-toggle"
                        title="삭제"
                        aria-label="삭제">×</button>
              </li>
              <input type="hidden" id="deleteMenuImg" name="deleteMenuImg" value="N"/>
            </c:when>
            <c:otherwise>
              <li class="file-uploader__empty">여기에 이미지를 끌어다 놓거나, 위에서 선택하세요</li>
            </c:otherwise>
          </c:choose>
        </ul>
      </div>

      <input type="hidden" name="imgPath" value="<c:out value='${data.imgPath}'/>"/>

      <div class="row row-3">
        <div class="field">
          <label>노출</label>
          <select name="visibleYn">
            <option value="Y" <c:if test="${empty data.visibleYn || data.visibleYn=='Y'}">selected</c:if>>Y</option>
            <option value="N" <c:if test="${data.visibleYn=='N'}">selected</c:if>>N</option>
          </select>
        </div>

        <div class="field">
          <label>품절</label>
          <select name="soldoutYn">
            <option value="N" <c:if test="${empty data.soldoutYn || data.soldoutYn=='N'}">selected</c:if>>N</option>
            <option value="Y" <c:if test="${data.soldoutYn=='Y'}">selected</c:if>>Y</option>
          </select>
        </div>

        <div class="field">
          <label>정렬</label>
          <input type="number" name="sortNo" value="${empty data.sortNo ? 0 : data.sortNo}" min="0"/>
        </div>
      </div>

      <div class="actions">
        <button class="btn btn--primary" type="submit">저장</button>
      </div>
    </form>
  </div>
</div>