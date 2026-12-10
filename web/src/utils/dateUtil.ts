/**
 * Independent time operation tool to facilitate subsequent switch to dayjs
 */
import moment from 'moment';

const DATE_TIME_FORMAT = 'YYYY-MM-DD HH:mm:ss';
const DATE_FORMAT = 'YYYY-MM-DD ';

export function formatToDateTime(
  date: moment.MomentInput = undefined,
  format = DATE_TIME_FORMAT,
): string {
  return moment(date).format(format);
}

export function formatToDate(date: moment.MomentInput = undefined, format = DATE_FORMAT): string {
  return moment(date).format(format);
}

export const dateUtil = moment;

  /**
 * 格式化毫秒秒
 * @param int  value 总毫秒秒数
 * @return string result 格式化后的字符串
 */
export const formatSeconds = function(value,type?:string) { //value-毫秒  type-类型
  var theTime = parseInt(value/1000);// 需要转换的时间毫秒秒 
  var theTime1 = 0;// 分 
  var theTime2 = 0;// 小时 
  var theTime3 = 0;// 天
  if(theTime > 60) { 
    theTime1 = parseInt(theTime/60); 
    theTime = parseInt(theTime%60); 
    if(theTime1 > 60) { 
      theTime2 = parseInt(theTime1/60); 
      theTime1 = parseInt(theTime1%60); 
      if(theTime2 > 24){
        //大于24小时
        theTime3 = parseInt(theTime2/24);
        theTime2 = parseInt(theTime2%24);
      }
    } 
  } 
  var result = '';
  if(type == 'day'){//返回天数
    result = ""+parseInt(value/1000/60/60/24); 
  }else if(type == 'hour'){ //返回小时
    result = ""+parseInt(value/1000/60/60); 
  }else if(type == 'minute'){ //返回分钟
    result = ""+parseInt(value/1000/60); 
  }else if(type == 'second'){ //返回秒
    result = ""+parseInt(value/1000);
  }else{
    if(theTime > 0){
      result = ""+parseInt(theTime)+"秒";
    }
    if(theTime1 > 0) { 
      result = ""+parseInt(theTime1)+"分"+result; 
    } 
    if(theTime2 > 0) { 
      result = ""+parseInt(theTime2)+"小时"+result; 
    } 
    if(theTime3 > 0) { 
      result = ""+parseInt(theTime3)+"天"+result; 
    }
  }
  return result; 
 }


 
//获取两日期之间日期列表函数
export const getdiffdate = function(stime:string,etime:string,dateType:number = 0):Array<string>{ //需要样式  stime: 2000-02-04  etime: 2000-10-05
  //初始化日期列表，数组
  var diffdate = new Array();
  var i=0;
  //开始日期小于等于结束日期,并循环
  while(stime<=etime){
    if(dateType == 1){
      diffdate[i] = moment(new Date(stime).getTime()).format('MM-DD')
    }else{
      diffdate[i] = stime;
    }
    
    //获取开始日期时间戳
    var stime_ts = new Date(stime).getTime();
    
    //增加一天时间戳后的日期
    var next_date = stime_ts + (24*60*60*1000);
    
    //拼接年月日，这里的月份会返回（0-11），所以要+1
    var next_dates_y = new Date(next_date).getFullYear()+'-';
    var next_dates_m = (new Date(next_date).getMonth()+1 < 10)?'0'+(new Date(next_date).getMonth()+1)+'-':(new Date(next_date).getMonth()+1)+'-';
    var next_dates_d = (new Date(next_date).getDate() < 10)?'0'+new Date(next_date).getDate():new Date(next_date).getDate();

    stime = next_dates_y+next_dates_m+next_dates_d;
    
    //增加数组key
    i++;
  }
  diffdate[0] = diffdate[0].split(' ')[0];
  return diffdate;
}
