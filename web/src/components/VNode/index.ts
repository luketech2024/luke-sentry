import { defineComponent } from 'vue';
export default defineComponent({
  props: {
    content: {
      type: [Object, String],
    },
  },
  render() {
    return this.content;
  },
});
