import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { STORE_INVENTORY, SHOPS } from '../constants'
import { getAllIngredients } from '../api/ingredients'
import { addToFridge } from '../api/fridge'

export default function StorePage() {
  const navigate = useNavigate()

  const allShops = [{ id: 'all', name: 'Все магазины', color: '#1e293b' }, ...SHOPS]

  const [activeShop, setActiveShop] = useState('all')
  const [searchQuery, setSearchQuery] = useState('')
  const [cart, setCart] = useState({})
  const [ingredients, setIngredients] = useState([])

  useEffect(() => {
    getAllIngredients().then(res => setIngredients(res.data))
  }, [])

  const handleAdd = (id) => {
    setCart(prev => ({ ...prev, [id]: (prev[id] || 0) + 1 }))
  }

  const handleRemove = (id) => {
    setCart(prev => ({ ...prev, [id]: Math.max((prev[id] || 0) - 1, 0) }))
  }

  const displayItems = useMemo(() => {
    let items = STORE_INVENTORY

    if (searchQuery) {
      items = items.filter(i =>
        i.name.toLowerCase().includes(searchQuery.toLowerCase())
      )
    }

    if (activeShop !== 'all') {
      return items.filter(i => i.shopId === activeShop)
    }

    const grouped = {}

    items.forEach(item => {
      if (!grouped[item.name] || item.price < grouped[item.name].price) {
        grouped[item.name] = { ...item, isBestPrice: true }
      }
    })

    return Object.values(grouped)
  }, [activeShop, searchQuery])

  const checkout = async () => {
    const itemsToBuy = displayItems
      .map(item => {
        const quantity = cart[item.id]
        if (!quantity) return null
        return { ...item, amount: item.step * quantity }
      })
      .filter(Boolean)

    if (itemsToBuy.length === 0) {
      alert('Выберите продукты!')
      return
    }

    for (const product of itemsToBuy) {
      const ingredient = ingredients.find(i =>
        i.name.toLowerCase() === product.name.toLowerCase()
      )

      if (ingredient) {
        try {
          await addToFridge(ingredient.id)
        } catch {}
      }
    }

    alert('Продукты успешно доставлены! Совпавшие продукты добавлены в холодильник.')
    navigate('/fridge')
  }

  const total = displayItems.reduce((sum, item) => {
    return sum + item.price * (cart[item.id] || 0)
  }, 0)

  return (
    <div className="page-container">
      <header className="page-header">
        <button className="back-btn" onClick={() => navigate('/')}>
          ← Назад к рецептам
        </button>

        <h1>Доставка продуктов</h1>
      </header>

      <div className="search-wrapper" style={{ marginBottom: '20px' }}>
        <span className="search-icon">🔍</span>

        <input
          placeholder="Поиск по всем продуктам..."
          value={searchQuery}
          onChange={e => setSearchQuery(e.target.value)}
          className="search-input"
        />
      </div>

      <div className="shop-selector">
        {allShops.map(s => (
          <button
            key={s.id}
            className={`shop-tab ${activeShop === s.id ? 'active' : ''}`}
            style={{ '--shop-color': s.color }}
            onClick={() => setActiveShop(s.id)}
          >
            {s.name}
          </button>
        ))}
      </div>

      <div className="store-grid">
        {displayItems.length === 0 && (
          <p style={{ color: '#64748b' }}>По вашему запросу ничего не найдено...</p>
        )}

        {displayItems.map(item => {
          const qty = cart[item.id] || 0

          return (
            <div key={item.id} className={`store-item ${qty > 0 ? 'selected' : ''}`}>
              <div className="item-img" style={{ backgroundImage: `url(${item.image})` }} />

              <div className="item-info">
                <h4>{item.name}</h4>

                {item.isBestPrice && activeShop === 'all' && (
                  <div
                    className="best-price-badge"
                    style={{ color: SHOPS.find(s => s.id === item.shopId)?.color }}
                  >
                    🏪 Дешевле в: {item.shopName}
                  </div>
                )}

                <div className="price-row">
                  <span className="price">{item.price.toFixed(2)} ₽</span>
                  <span className="unit">за {item.step} {item.unit}</span>
                </div>

                <div className="counter-row">
                  {qty > 0 ? (
                    <div className="amount-controls">
                      <button onClick={() => handleRemove(item.id)}>-</button>
                      <span>{qty * item.step} {item.unit}</span>
                      <button onClick={() => handleAdd(item.id)}>+</button>
                    </div>
                  ) : (
                    <button className="add-to-cart-btn" onClick={() => handleAdd(item.id)}>
                      Добавить
                    </button>
                  )}
                </div>
              </div>
            </div>
          )
        })}
      </div>

      {total > 0 && (
        <div className="checkout-bar">
          <div className="total-price">
            Итого: <b>{total.toFixed(2)} ₽</b>
          </div>

          <button className="btn-primary" onClick={checkout}>
            Оплатить и заказать
          </button>
        </div>
      )}
    </div>
  )
}