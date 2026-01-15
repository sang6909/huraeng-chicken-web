package egovframework.hoprestaurant.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 공휴일 VO - TB_PUBLIC_HOLIDAY 매핑
 */
public class PublicHolidayVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 공휴일 PK */
	private Long holiId;

	/** 공휴일 날짜 (양력, TRUNC 기준) */
	private Date holiDate;

	/** 공휴일명 (예: 설날, 추석, 광복절 등) */
	private String holiName;

	/** 고정 공휴일 여부 (Y: 매년 반복, N: 해당 연도만) */
	private String isFixedYn;

	/** 사용 여부 (Y/N) */
	private String useYn;

	/** 등록자 ID */
	private String regId;

	/** 등록일시 */
	private Date regDt;

	private String holiDateYmd;

	/*
	 * ========================= getter / setter =========================
	 */

	public Long getHoliId() {
		return holiId;
	}

	public void setHoliId(Long holiId) {
		this.holiId = holiId;
	}

	public Date getHoliDate() {
		return holiDate;
	}

	public void setHoliDate(Date holiDate) {
		this.holiDate = holiDate;
	}

	public String getHoliName() {
		return holiName;
	}

	public void setHoliName(String holiName) {
		this.holiName = holiName;
	}

	public String getIsFixedYn() {
		return isFixedYn;
	}

	public void setIsFixedYn(String isFixedYn) {
		this.isFixedYn = isFixedYn;
	}

	public String getUseYn() {
		return useYn;
	}

	public void setUseYn(String useYn) {
		this.useYn = useYn;
	}

	public String getRegId() {
		return regId;
	}

	public void setRegId(String regId) {
		this.regId = regId;
	}

	public Date getRegDt() {
		return regDt;
	}

	public void setRegDt(Date regDt) {
		this.regDt = regDt;
	}

	public String getHoliDateYmd() {
		return holiDateYmd;
	}

	public void setHoliDateYmd(String holiDateYmd) {
		this.holiDateYmd = holiDateYmd;
	}

}
