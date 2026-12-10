export class LimitSizeQueue<T> {
  items: T[];
  limitSize: number;
  constructor(initArr: T[], limitSize: number) {
    this.items = initArr;
    this.limitSize = limitSize;
  }
  add(item) {
    this.items.push(item);
    if (this.items.length > this.limitSize) this.items.shift();
  }
}
