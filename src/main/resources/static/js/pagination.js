/**
 * 幕间集 · 通用翻页组件
 * 用法：给列表容器加 class="paginated-container" data-page-size="15"
 *       给每个条目加 class="paginated-item"
 *       条目数 > page-size 时自动出现翻页控件
 */
(function () {
  document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('.paginated-container').forEach(initPagination);
  });

  function initPagination(container) {
    const pageSize = parseInt(container.getAttribute('data-page-size')) || 15;
    const items = container.querySelectorAll('.paginated-item');
    if (items.length <= pageSize) return;

    const totalPages = Math.ceil(items.length / pageSize);
    let currentPage = 1;

    // 创建翻页控件
    const controls = document.createElement('div');
    controls.className = 'pagination-controls';
    container.insertAdjacentElement('afterend', controls);

    function render() {
      // 显示/隐藏条目
      items.forEach(function (item, i) {
        const page = Math.floor(i / pageSize) + 1;
        item.classList.toggle('paginated-hidden', page !== currentPage);
      });

      // 构建控件
      let html = '';

      // 上一页
      html += '<button class="page-btn page-prev"';
      if (currentPage === 1) html += ' disabled';
      html += ' title="上一页">‹</button>';

      // 页码
      const pages = getPageRange(currentPage, totalPages, 7);
      if (pages[0] > 1) {
        html += '<button class="page-btn page-num" data-page="1">1</button>';
        if (pages[0] > 2) html += '<span class="page-ellipsis">…</span>';
      }

      pages.forEach(function (p) {
        html += '<button class="page-btn page-num';
        if (p === currentPage) html += ' active';
        html += '" data-page="' + p + '">' + p + '</button>';
      });

      if (pages[pages.length - 1] < totalPages) {
        if (pages[pages.length - 1] < totalPages - 1) html += '<span class="page-ellipsis">…</span>';
        html += '<button class="page-btn page-num" data-page="' + totalPages + '">' + totalPages + '</button>';
      }

      // 下一页
      html += '<button class="page-btn page-next"';
      if (currentPage === totalPages) html += ' disabled';
      html += ' title="下一页">›</button>';

      // 总条数
      html += '<span class="page-info">共 ' + items.length + ' 条</span>';

      controls.innerHTML = html;

      // 绑定事件
      controls.querySelectorAll('.page-num').forEach(function (btn) {
        btn.addEventListener('click', function () {
          currentPage = parseInt(this.getAttribute('data-page'));
          render();
          container.scrollIntoView({ behavior: 'smooth', block: 'start' });
        });
      });

      controls.querySelector('.page-prev').addEventListener('click', function () {
        if (currentPage > 1) { currentPage--; render(); container.scrollIntoView({ behavior: 'smooth', block: 'start' }); }
      });

      controls.querySelector('.page-next').addEventListener('click', function () {
        if (currentPage < totalPages) { currentPage++; render(); container.scrollIntoView({ behavior: 'smooth', block: 'start' }); }
      });
    }

    render();
  }

  /** 生成页码范围，始终包含当前页，最多 maxLen 个 */
  function getPageRange(current, total, maxLen) {
    if (total <= maxLen) {
      var arr = [];
      for (var i = 1; i <= total; i++) arr.push(i);
      return arr;
    }
    var half = Math.floor((maxLen - 1) / 2);
    var start = current - half;
    var end = current + half;
    if (start < 1) { end += (1 - start); start = 1; }
    if (end > total) { start -= (end - total); end = total; }
    if (start < 1) start = 1;
    var result = [];
    for (var i = start; i <= end; i++) result.push(i);
    return result;
  }
})();
