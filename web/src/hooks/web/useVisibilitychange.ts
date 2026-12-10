import {ref} from 'vue';
//监控页面隐藏
export default function(){
  let isHidden = ref(false)
  document.addEventListener('visibilitychange', function() {
    isHidden.value = document.hidden;
  });
  return {isHidden}
}
