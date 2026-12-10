const modules = import.meta.globEager('../../../mock/**/*.ts');

const mockModules: any[] = [];
Object.keys(modules).forEach((key) => {
  if (key.includes('/_')) {
    return;
  }
  mockModules.push(...modules[key].default);
});

class MockRequest {
  _base(options) {
    const { url } = options;
    // 兼容 POST
    if (options.params) {
      options.body = { ...options.params };
    }
    const p = new Promise((resolve) => {
      setTimeout(() => {
        const resObj = mockModules.find((item) => item.url === '/api' + url);
        console.log(resObj.response(options));
        resolve(resObj.response(options).data);
      }, 500);
    });

    return p;
  }

  post<T = any>(options: any, other?: any) {
    return this._base(options);
  }

  get<T = any>(options: any, other?: any) {
    return this._base(options);
  }
}

export default MockRequest;
