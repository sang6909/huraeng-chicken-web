package egovframework.hoprestaurant.vo;

import java.io.Serializable;

public class AdminStatVO implements Serializable {
	private static final long serialVersionUID = 1L;

	private Integer totalMenu;
	private Integer visibleMenu;
	private Integer soldOutMenu;
	private Integer signatureMenu; // 일단 두고, 없으면 null 처리

	public Integer getTotalMenu() {
		return totalMenu;
	}

	public void setTotalMenu(Integer totalMenu) {
		this.totalMenu = totalMenu;
	}

	public Integer getVisibleMenu() {
		return visibleMenu;
	}

	public void setVisibleMenu(Integer visibleMenu) {
		this.visibleMenu = visibleMenu;
	}

	public Integer getSoldOutMenu() {
		return soldOutMenu;
	}

	public void setSoldOutMenu(Integer soldOutMenu) {
		this.soldOutMenu = soldOutMenu;
	}

	public Integer getSignatureMenu() {
		return signatureMenu;
	}

	public void setSignatureMenu(Integer signatureMenu) {
		this.signatureMenu = signatureMenu;
	}
}