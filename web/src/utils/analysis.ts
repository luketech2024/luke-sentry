interface ErrTextListType{
  type:string;
  errNum:number;
  lineNum:number;
  errText:string;
}

// @ts-ignore
window.sourceMap.SourceMapConsumer.initialize({
  'lib/mappings.wasm': '/mappings.wasm',
});

export const analysis = async (url, line, column, callback) => {
  let mapData = '';
  await fetch(url).then((res) => {
    let resJson = res.json();
    if(resJson){
      resJson.then(obj=>{
        mapData = obj
      },err=>{//报错
        callback('err',err)
      })
    }
    return resJson
  });
  // @ts-ignore
  const consumer = await new window.sourceMap.SourceMapConsumer(mapData);
  const result = consumer.originalPositionFor({
    line,
    column,
  });
  // 根据源文件名寻找对应源文件
  const sourceIndex = consumer.sources.findIndex((item) => item === result.source);
  const sourceContent = consumer.sourcesContent[sourceIndex];
  const contentRowArr = sourceContent.split('\n'); //切分
  // 源代码位置
  // 接下来根据行和列可获取更加具体的位置
  let errTextList:Array<ErrTextListType> = [];

  //x-报错展示行数
  let x = 9;
  const n = result.line - Math.floor(x / 2) < 1 ? 1 : result.line - Math.floor(x / 2); 
  for (let i = 0; i < x; i++) {
    if(i <= contentRowArr.length){
      errTextList.push({
        type:distinguish(contentRowArr,n+i-1),//判断代码属于哪一类
        errNum: result.line,//报错行数
        lineNum: n + i,  //行数（n 最小从1开始计算）
        errText: contentRowArr[n - 1 + i],//行数对应的源代码（n - 1：下标从0开始）
      });
    }
  }
  
  console.log(errTextList, 'errTextList');
  // console.log(contentRowArr[result.line - 1]);
  callback(errTextList);
  consumer.destroy();
};


// 区分代码
function distinguish(contentRowArr:Array<string>,index:Number):string{
  // 找出代码分界的位置
  let html = -1;
  let js = -1;
  let css = -1;
  for(var i = 0; i < contentRowArr.length; i++){
    if(contentRowArr[i].indexOf('</template>') != -1){
      html = i;
    }else if(contentRowArr[i].indexOf('</script>') != -1){
      js = i;
    }else if(contentRowArr[i].indexOf('</style>') != -1){
      css = i;
    }
  }
  if(index <= html){
    return 'language-html'
  }else if(index <= js){
    return 'language-javascript'
  }else if(index <= css){
    return 'language-css'
  }else{
    return ''
  }
}


