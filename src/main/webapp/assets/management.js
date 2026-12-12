// Phụ trách: Hoàng Gia Khiêm. Tương tác form quản lý; mọi kiểm tra chính vẫn ở Servlet.
(() => {
  document.querySelectorAll('[data-add-field]').forEach(button => {
    button.addEventListener('click', () => {
      const name = button.dataset.addField;
      const target = document.querySelector(`[data-field-rows="${name}"]`);
      if (!target || target.children.length >= 30) return;
      const row = document.createElement('div');
      row.className = 'spec-row';
      const label = document.createElement('input');
      label.name = name + '_label'; label.maxLength = 80;
      label.placeholder = 'Tên'; label.setAttribute('aria-label', 'Tên thông số hoặc trang bị');
      const value = document.createElement('input');
      value.name = name + '_value'; value.maxLength = 500;
      value.placeholder = 'Giá trị'; value.setAttribute('aria-label', 'Giá trị thông số hoặc trang bị');
      const remove = document.createElement('button');
      remove.type = 'button'; remove.className = 'text'; remove.dataset.removeField = '';
      remove.textContent = 'Xóa dòng';
      row.append(label, value, remove); target.append(row); label.focus();
    });
  });
  document.addEventListener('click', event => {
    const button = event.target.closest('[data-remove-field]');
    if (button) button.closest('.spec-row').remove();
  });
  document.querySelectorAll('[data-file-preview]').forEach(input => {
    let url;
    input.addEventListener('change', () => {
      if (url) URL.revokeObjectURL(url);
      let image = input.parentElement.querySelector('.file-preview');
      if (!input.files.length) { if (image) image.remove(); return; }
      if (!image) {
        image = document.createElement('img'); image.className = 'file-preview';
        image.alt = 'Ảnh mới đang chọn, chưa lưu'; input.after(image);
      }
      url = URL.createObjectURL(input.files[0]); image.src = url;
    });
  });
})();

// Bốn tab biên tập xe; dữ liệu vẫn gửi bằng form Servlet/JSP.
(() => {
 const root=document.querySelector('[data-vehicle-editor]');if(!root)return;
 const tabs=[...root.querySelectorAll('[data-editor-tab]')],panels=[...root.querySelectorAll('[data-editor-panel]')],actions=root.querySelector('[data-main-actions]');
 function show(key){tabs.forEach(b=>b.setAttribute('aria-selected',String(b.dataset.editorTab===key)));panels.forEach(p=>p.hidden=p.dataset.editorPanel!==key);actions.hidden=key==='variants';}
 tabs.forEach(b=>b.addEventListener('click',()=>show(b.dataset.editorTab)));
 const hash=location.hash;show(hash==='#phien-ban'?'variants':hash==='#anh-chi-tiet'?'images':hash==='#thong-so'?'specs':root.dataset.editorStart||'overview');
 root.querySelector('#vehicle-main-form')?.addEventListener('invalid',event=>{const pane=event.target.closest('[data-editor-panel]');if(pane){show(pane.dataset.editorPanel);setTimeout(()=>event.target.focus(),0);}},true);
 const feedback=root.querySelector('[data-editor-feedback]');root.querySelector('#vehicle-main-form')?.addEventListener('input',()=>{feedback.textContent='Có thay đổi chưa lưu';feedback.classList.add('unsaved');});
})();
