package com.bisp.common.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

public class ObjUtil {
	private static final int DEFAULT_DIV_SCALE = 10;
	private static final String[] NUM = new String[]{"0", "1", "2", "3", "4", "5", "6", "7", "8", "9"};
	private static final String msgStr = "The scale must be a positive integer or zero";
	public static String getObjValue(Object obj) {
		String temp = "";
		if (obj != null && obj.toString().toLowerCase().equals("null")) {
			temp = "";
		} else if (obj == null) {
			temp = "";
		} else {
			temp = obj.toString().trim();
		}
		return temp;
	}

	private static final Logger log = LoggerFactory.getLogger(ObjUtil.class);
	/**
	 * 返回对象的值 如果为null  也返回空
	 * @param obj 普通对象
	 * @return 对象的值
	 */
	public static String getObjValue(Object obj, boolean isTrim) {
		String temp=getObjValue(obj);
		if(isTrim){
			temp.trim();
		}
		return temp;
	}
	public static String getObjValue(List list, int index) {
		String temp = "";
		if(list==null || list.size()<index+1){
			return "";
		}
		Object obj = list.get(index);
		if (obj != null && obj.toString().toLowerCase().equals("null")) {
			temp = "";
		} else if (obj == null) {
			temp = "";
		} else {
			temp = obj.toString().trim();
		}
		return temp;
	}
	public static String getObjValue(Object obj, String defValue) {
		String temp = "";
		if (obj!= null && obj.toString().toLowerCase().equals("null")) {
			temp = defValue;
		} else if (obj == null) {
			temp = defValue;
		} else {
			temp = obj.toString().trim();
		}
		if(temp.equals("") || temp.equals("null")){
			temp=defValue;
		}
		return temp;
	}

	public static int getObjInt(Object obj) {
		String temp = "";
		if (obj != null && obj.toString().toLowerCase().equals("null")) {
			temp = "0";
		} else if (obj == null) {
			temp = "0";
		} else {
			temp = obj.toString().trim();
		}
		try {
			return Integer.parseInt(temp);
		} catch (Exception e) {
			return 0;
		}
	}

	public static long getObjLong(Object obj) {
		String temp = "";
		if (obj != null && obj.toString().toLowerCase().equals("null")) {
			temp = "0";
		} else if (obj == null) {
			temp = "0";
		} else {
			temp = obj.toString().trim();
		}
		try {
			return Long.parseLong(temp);
		} catch (Exception e) {
			return 0;
		}
	}
	/**
	 *
	 * @param len	小数长度
	 * @return	格式后人民币样式	如1945.23格式后1,945.23
	 */
	public static String formatMoney(Object obj, int len){
		String tmp=getObjValue(obj,"0.00");
		if (tmp.equals("")) {
			return "";
		}
		NumberFormat formater = null;
		double num = Double.parseDouble(tmp);
		if (len == 0) {
			formater = new DecimalFormat("###,###");
		} else {
			StringBuffer buff = new StringBuffer();
			buff.append("###,###.");
			for (int i = 0; i < len; i++) {
				buff.append("#");
			}
			formater = new DecimalFormat(buff.toString());
		}
		String result = formater.format(num);
		StringBuilder sb=new StringBuilder(result);
		if(sb.toString().indexOf(".") == -1){
			sb.append(.00);
//			result = result + ".00";
		}else{
			tmp=sb.toString().split("\\.")[1];
			for(int i=0;i<len-tmp.length();i++ ){
//				result=result+"0";
				sb.append("0");
			}
		}
//		return result;
		return sb.toString();
	}
	/**
	 * 提供精确的加法运算。
	 * @param v1
	 * @param v2
	 * @return 两个参数的和
	 */
	public static double add(double v1, double v2){
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.add(b2).doubleValue();
	}

	/**
	 * 提供精确的加法运算
	 * @param v1
	 * @param v2
	 * @return 两个参数数学加和，以字符串格式返回
	 */
	public static String add(String v1, String v2){
		BigDecimal b1 = new BigDecimal(getObjValue(v1,"0.00"));
		BigDecimal b2 = new BigDecimal(getObjValue(v2,"0.00"));
		return b1.add(b2).toString();
	}

	/**
	 * 提供精确的减法运算。
	 * @param v1
	 * @param v2
	 * @return 两个参数的差
	 */
	public static double subtract(double v1, double v2){
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.subtract(b2).doubleValue();
	}

	/**
	 * 提供精确的减法运算
	 * @param v1
	 * @param v2
	 * @return 两个参数数学差，以字符串格式返回
	 */
	public static String subtract(String v1, String v2){
		BigDecimal b1 = new BigDecimal(getObjValue(v1,"0.00"));
		BigDecimal b2 = new BigDecimal(getObjValue(v2,"0.00"));
		return b1.subtract(b2).toString();
	}

	/**
	 * 提供精确的乘法运算
	 * @param v1
	 * @param v2
	 * @return 两个参数的积
	 */
	public static double multiply(double v1, double v2){
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.multiply(b2).doubleValue();
	}

	/**
	 * 提供精确的乘法运算
	 * @param v1
	 * @param v2
	 * @return 两个参数的数学积，以字符串格式返回
	 */
	public static String multiply(String v1, String v2){
		BigDecimal b1 = new BigDecimal(getObjValue(v1,"0.00"));
		BigDecimal b2 = new BigDecimal(getObjValue(v2,"0.00"));
		return b1.multiply(b2).toString();
	}

	/**
	 * 提供（相对）精确的除法运算，当发生除不尽的情况时，精确到小数点以后10位，以后的数字四舍五入,舍入模式采用ROUND_HALF_EVEN
	 * @param v1
	 * @param v2
	 * @return 两个参数的商
	 */
	public static double divide(double v1, double v2){
		return divide(v1, v2, DEFAULT_DIV_SCALE);
	}

	/**
	 * 提供（相对）精确的除法运算。当发生除不尽的情况时，由scale参数指定精度，以后的数字四舍五入。舍入模式采用ROUND_HALF_EVEN
	 * @param v1
	 * @param v2
	 * @param scale  表示需要精确到小数点以后几位。
	 * @return 两个参数的商
	 */
	public static double divide(double v1, double v2, int scale){
		return divide(v1, v2, scale, BigDecimal.ROUND_HALF_EVEN);
	}

	/**
	 * 提供（相对）精确的除法运算。当发生除不尽的情况时，由scale参数指定精度，以后的数字四舍五入。舍入模式采用用户指定舍入模式
	 * @param v1
	 * @param v2
	 * @param scale  表示需要精确到小数点以后几位
	 * @param round_mode 表示用户指定的舍入模式
	 * @return 两个参数的商
	 */
	public static double divide(double v1, double v2, int scale, int round_mode) {
		if (scale < 0){
			throw new IllegalArgumentException(msgStr);
		}
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.divide(b2, scale, round_mode).doubleValue();
	}

	/**
	 * 提供（相对）精确的除法运算，当发生除不尽的情况时，精确到小数点以后10位，以后的数字四舍五入,舍入模式采用ROUND_HALF_EVEN
	 * @param v1
	 * @param v2
	 * @return 两个参数的商，以字符串格式返回
	 */
	public static String divide(String v1, String v2){
		return divide(v1, v2, DEFAULT_DIV_SCALE);
	}

	/**
	 * 提供（相对）精确的除法运算。当发生除不尽的情况时，由scale参数指定精度，以后的数字四舍五入。舍入模式采用ROUND_HALF_EVEN
	 * @param v1
	 * @param v2
	 * @param scale 表示需要精确到小数点以后几位
	 * @return 两个参数的商，以字符串格式返回
	 */
	public static String divide(String v1, String v2, int scale){
		return divide(v1, v2, DEFAULT_DIV_SCALE, BigDecimal.ROUND_HALF_EVEN);
	}

	/**
	 * 提供（相对）精确的除法运算。当发生除不尽的情况时，由scale参数指定精度，以后的数字四舍五入。舍入模式采用用户指定舍入模式
	 * @param v1
	 * @param v2
	 * @param scale 表示需要精确到小数点以后几位
	 * @param round_mode 表示用户指定的舍入模式
	 * @return 两个参数的商，以字符串格式返回
	 */
	public static String divide(String v1, String v2, int scale, int round_mode){
		if (scale < 0){
			throw new IllegalArgumentException(msgStr);
		}
		BigDecimal b1 = new BigDecimal(getObjValue(v1,"0.00"));
		BigDecimal b2 = new BigDecimal(getObjValue(v2,"0.00"));
		return b1.divide(b2, scale, round_mode).toString();
	}

	/**
	 * 提供精确的小数位四舍五入处理,舍入模式采用ROUND_HALF_EVEN
	 * @param v 需要四舍五入的数字
	 * @param scale 小数点后保留几位
	 * @return 四舍五入后的结果
	 */
	public static double round(double v, int scale){
		return round(v, scale, BigDecimal.ROUND_HALF_EVEN);
	}

	/**
	 * 提供精确的小数位四舍五入处理
	 * @param v 需要四舍五入的数字
	 * @param scale 小数点后保留几位
	 * @param round_mode  指定的舍入模式
	 * @return 四舍五入后的结果
	 */
	public static double round(double v, int scale, int round_mode){
		if (scale < 0){
			throw new IllegalArgumentException(msgStr);
		}
		BigDecimal b = new BigDecimal(Double.toString(v));
		return b.setScale(scale, round_mode).doubleValue();
	}
	/**
	 * 提供精确的小数位四舍五入处理
	 * @param v 需要四舍五入的数字
	 * @param scale 小数点后保留几位
	 * @param round_mode 指定的舍入模式
	 * @return 四舍五入后的结果，以字符串格式返回
	 */
	public static String round(String v, int scale, int round_mode){
		if (scale < 0){
			throw new IllegalArgumentException(msgStr);
		}
		BigDecimal b = new BigDecimal(v);
		return b.setScale(scale, round_mode).toString();
	}
	/**
	 * 提供精确的小数位四舍五入处理,舍入模式采用ROUND_HALF_EVEN
	 * @param v 需要四舍五入的数字
	 * @param scale 小数点后保留几位
	 * @return 四舍五入后的结果，以字符串格式返回
	 */
	public static String round(String v, int scale){
		return round(v, scale, BigDecimal.ROUND_HALF_EVEN);
	}
	/**
	 * 提供精确的小数位四舍五入处理,舍入模式采用ROUND_HALF_EVEN
	 * @param v 需要四舍五入的数字
	 * @param scale 小数点后保留几位
	 * @return 四舍五入后的结果，以字符串格式返回
	 */
	public static String round(Object v, int scale){
		return round(v, scale, BigDecimal.ROUND_HALF_EVEN);
	}
	/**
	 * 提供精确的小数位四舍五入处理
	 * @param v 需要四舍五入的对象
	 * @param scale 小数点后保留几位
	 * @param round_mode 指定的舍入模式
	 * @return 四舍五入后的结果，以字符串格式返回
	 */
	public static String round(Object v, int scale, int round_mode){
		return round(getObjValue(v,"0.00"),scale, round_mode).toString();
	}

	private static Random random= new Random();
	/**
	 *
	 * @return
	 */
	public static int getRandomNum(int step){
		int result = random.nextInt(step);
		return result;
	}
	/**
	 * 返回中文年月日时分秒
	 * @param datetime 格式为2014-10-27 14:33:33的时间字符串
	 * @return 例如2014年10月27日 14时33分33秒
	 */
	public static String getNyrSfm(String datetime){
		datetime=getObjValue(datetime);
		if(datetime.equals("")){
			return datetime;
		}
		try{
			SimpleDateFormat spf = null;
			SimpleDateFormat spfNyr= null;
			if(datetime.length()>10 && datetime.length()<17){
				spf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
				spfNyr=new SimpleDateFormat("yyyy年MM月dd日 HH时mm分");
			}else if(datetime.length()==10){
				spf = new SimpleDateFormat("yyyy-MM-dd");
				spfNyr=new SimpleDateFormat("yyyy年MM月dd日");
			}else{
				spf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				spfNyr=new SimpleDateFormat("yyyy年MM月dd日 HH时mm分ss秒");
			}
			Date date=spf.parse(datetime);
			datetime=spfNyr.format(date);
		}catch(Exception e){
			//e.printStackTrace();
		}
		return datetime;

	}

	/**
	 * 返回2014-10-27 14:33:33
	 * @param datetime 格式为2014年10月27日 14时33分33秒的时间字符串
	 * @return 例如2014-10-27 14:33:33
	 */
	public static String getYMDHMS(String datetime){
		datetime=getObjValue(datetime);
		if(datetime.equals("")){
			return datetime;
		}
		try{
			SimpleDateFormat spf=null ;
			SimpleDateFormat spfYMD = null;
			if(datetime.contains("时") && datetime.contains("分")  && datetime.contains("秒")){
				spf=new SimpleDateFormat("yyyy年MM月dd日 HH时mm分ss秒");
				spfYMD=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			}else if(datetime.contains("时") && datetime.contains("分") ){
				spf=new SimpleDateFormat("yyyy年MM月dd日 HH时mm分");
				spfYMD=new SimpleDateFormat("yyyy-MM-dd HH:mm");
			}else{
				spf=new SimpleDateFormat("yyyy年MM月dd日");
				spfYMD=new SimpleDateFormat("yyyy-MM-dd");
			}
			Date date=spf.parse(datetime);
			datetime=spfYMD.format(date);
		}catch(Exception e){
			//e.printStackTrace();
		}
		return datetime;
	}
	/**
	 * 返回左侧补零的字符串
	 * @param num		补零的数字
	 * @param length	返回长度
	 * @return
	 */
	public static String getLpad(int num, int length) {
		String tmp = "000000000000" + num;
		return tmp.substring(tmp.length() - length);
	}
	/**
	 * 返回左侧补零的字符串
	 * @param tmpStr		补零的字符
	 * @param length	返回长度
	 * @return
	 */
	public static String getLpad(String tmpStr, int length) {
		String tmp = "000000000000" + tmpStr;
		return tmp.substring(tmp.length() - length);
	}
	/**
	 * 将需要计算的百分比转换为小数
	 * @param obj
	 * @param pointsize
	 * @return	百分比计算的值(不带%号)
	 */
	public static String getObjPctValue(Object obj, int pointsize){
		String temp=getObjValue(obj,true);
		try{
			if(temp.indexOf("%")>0){
				temp=temp.substring(0,temp.length()-1);
			}
			temp=round(divide(temp,"100"),pointsize);
		}catch(Exception e){
			temp="";
			StringBuilder builder = new StringBuilder(temp);
			for(int i=0;i<pointsize;i++){
//				temp=temp+"0";
				builder.append("0");
			}
			if(pointsize>0){
//				temp="0."+temp;
				builder.append("0").append(builder.toString());
			}
			temp = builder.toString();
		}
		return temp;
	}

	/**
	 * 分割中文字符串
	 * @param cnstr	中文字符串
	 * @param perlength	每个字符串的长度
	 * @return
	 */
	public static String[] splitCn(String cnstr, int perlength){
		String chineseCharacter = "GBK";
		try {
			byte[] b = cnstr.getBytes(chineseCharacter);
			if(b.length<perlength){
				return new String[]{cnstr};
			}else{
				List<String> ls = new ArrayList<String>();
//				String one = "";
				StringBuilder one = new StringBuilder();
				String[] cnarr = cnstr.split("");
				int newlength = 0;
				for(int i=0; i<cnarr.length; i++){
					newlength += cnarr[i].getBytes(chineseCharacter).length;
					if(newlength>perlength){
//						ls.add(one);
//						one = cnarr[i];
//						newlength = cnarr[i].getBytes(chineseCharacter).length;
						//-------------------------------------
						ls.add(one.toString());
						one = new StringBuilder();
						one.append(cnarr[i]);
						newlength = cnarr[i].getBytes(chineseCharacter).length;
					}else if(newlength==perlength){
						ls.add(one+cnarr[i]);
						one = new StringBuilder();
						one.append("");
//						one = "";
						newlength = 0;
					}else{
//						one += cnarr[i];
						one.append(cnarr[i]);
					}
				}
				if(0<newlength && newlength<perlength){
					ls.add(one.toString());
				}
				return ls.toArray(new String[ls.size()]);
			}
		} catch (UnsupportedEncodingException e) {
			log.error(e.getMessage(),e);
			return new String[]{cnstr};
		}
	}
	/**
	 * 根据最大数字和需要随机数个数返回随机数且不能重复
	 * @param step 最大数字
	 * @param size 需要个数
	 * @return
	 */
	public static String[] getRandomNum(int step, int size){
		String arr[]=new String[size];
		step=step+1;
		StringBuilder arrStr = new StringBuilder();
		for(int i=0;i<size;i++){
			for(int m=0;m<step;m++){
				String strTmp=getRandomNum(step)+"";
				//System.out.println(i+"\t"+strTmp);
				if(arrStr.indexOf(";"+strTmp+";")<0){
					arr[i]=strTmp;
					arrStr.append(arrStr)
							.append(";")
							.append(strTmp)
							.append(";");
//					arrStr=arrStr+";"+strTmp+";";
					break;
				}
			}
		}
		return arr;
	}

	public static String getRandomNumber(int len) {
		StringBuilder randomCode = new StringBuilder();
		for(int i = 0; i < len; ++i) {
			int number = (int)(Math.random() * 10.0D);
			randomCode.append(randomCode)
					.append(NUM[number]);
//			randomCode = randomCode + NUM[number];
		}

		return randomCode.toString();
	}
}
