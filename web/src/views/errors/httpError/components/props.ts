import { PropType } from 'vue';

export interface BasicProps {
  width?: string;
  height?: string;
  dayData?: number[];
}
export const basicProps = {
  width: {
    type: String as PropType<string>,
    default: '100%',
  },
  height: {
    type: String as PropType<string>,
    default: '280px',
  },
  dayData:{
    type: Array as PropType<Array<number>>,
    default(){
      return [0]
    }
  }
};
