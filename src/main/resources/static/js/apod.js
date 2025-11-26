async function loadGallery() {
  try {
    const count = Number(recentCount.value) || 12;
    const items = await apiGet(baseURL + `/api/apod/recent?count=${count}`);
    renderGallery(items);
  } catch (err) {
    gallery.innerHTML = `<div class="muted">Failed to load gallery. ${err.message || ''}</div>`;
  }
}

function renderGallery(items) {
  gallery.innerHTML = '';
  if (!Array.isArray(items) || items.length === 0) {
    gallery.innerHTML = '<div class="muted">No recent items available.</div>';
    return;
  }

  items.forEach(item => {
    const thumb = document.createElement('div');
    thumb.className = 'thumb';
    thumb.setAttribute('role','button');
    thumb.setAttribute('tabindex','0');

    const img = document.createElement('img');
    const titleText = item.title || '(no title)';

    if (item.media_type === 'image' && item.url) {
      img.src = item.url;
      img.alt = titleText;
    } else {
      // Show placeholder for non-image or error
      img.src = 'https://via.placeholder.com/160x110?text=No+Image';
      img.alt = 'No image';
    }

    const t = document.createElement('div');
    t.className = 't';

    // Show error message if exists
    if (item.error) {
      t.textContent = `(Error: ${item.error}) ${item.date}`;
    } else {
      t.textContent = `${titleText}${item.date ? ' — ' + item.date : ''}`;
    }

    thumb.appendChild(img);
    thumb.appendChild(t);

    // Open modal only if image available
    thumb.addEventListener('click', () => {
      if (!item.error) openModal(item);
    });
    thumb.addEventListener('keydown', (e) => {
      if (e.key === 'Enter' && !item.error) openModal(item);
    });

    gallery.appendChild(thumb);
  });
}
