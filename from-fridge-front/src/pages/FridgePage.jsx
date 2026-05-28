import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getFridge, addToFridge, removeFromFridge } from '../api/fridge'
import { getAllIngredients } from '../api/ingredients'

export default function FridgePage() {
  const navigate = useNavigate()

  const [fridge, setFridge] = useState([])
  const [ingredients, setIngredients] = useState([])
  const [showAdd, setShowAdd] = useState(false)
  const [search, setSearch] = useState('')

  useEffect(() => {
    loadData()
  }, [])

  const loadData = async () => {
    const [fridgeRes, ingredientsRes] = await Promise.all([
      getFridge(),
      getAllIngredients()
    ])

    setFridge(fridgeRes.data)
    setIngredients(ingredientsRes.data)
  }

  const filteredIngredients = useMemo(() => {
    return ingredients.filter(i =>
      i.name.toLowerCase().includes(search.toLowerCase()) &&
      !fridge.find(f => f.ingredientId === i.id)
    )
  }, [ingredients, fridge, search])

  const addItem = async (ingredient) => {
    await addToFridge(ingredient.id)

    setFridge(prev => [
      ...prev,
      {
        ingredientId: ingredient.id,
        ingredientName: ingredient.name
      }
    ])

    setSearch('')
    setShowAdd(false)
  }

  const removeItem = async (ingredientId) => {
    await removeFromFridge(ingredientId)
    setFridge(prev => prev.filter(i => i.ingredientId !== ingredientId))
  }

  const freezer = fridge.slice(0, Math.ceil(fridge.length / 3))
  const main = fridge.slice(Math.ceil(fridge.length / 3))

  return (
    <div className="page-container bg-gray">
      <header className="page-header flex-between">
        <div style={{ display: 'flex', gap: '1rem', alignItems: 'center' }}>
          <button className="back-btn" onClick={() => navigate('/')}>← Назад</button>
          <h1>Мой холодильник</h1>
        </div>

        <div style={{ display: 'flex', gap: '12px' }}>
          <button className="modern-btn green" onClick={() => setShowAdd(true)}>
            + Добавить продукт
          </button>

          <button className="btn-primary" onClick={() => navigate('/')}>
            🔍 Найти рецепты
          </button>
        </div>
      </header>

      <div className="kitchen-container">
        <div className="storage-unit dry-storage">
          <div className="storage-header">Шкаф / морозилка 🥫</div>

          <div className="shelves">
            {freezer.length === 0 ? (
              <span className="empty-msg">Пусто</span>
            ) : (
              freezer.map(item => (
                <FoodTag
                  key={item.ingredientId}
                  item={item}
                  onRemove={removeItem}
                />
              ))
            )}
          </div>
        </div>

        <div className="storage-unit fridge-storage">
          <div className="storage-header">Холодильник ❄️</div>

          <div className="shelves">
            {main.length === 0 ? (
              <span className="empty-msg">Добавьте продукты</span>
            ) : (
              main.map(item => (
                <FoodTag
                  key={item.ingredientId}
                  item={item}
                  onRemove={removeItem}
                />
              ))
            )}
          </div>
        </div>
      </div>

      {showAdd && (
        <div className="modal-overlay" onClick={() => setShowAdd(false)}>
          <div className="modal-content mini" onClick={e => e.stopPropagation()}>
            <button className="close-btn" onClick={() => setShowAdd(false)}>✕</button>

            <h2>Что добавим?</h2>

            <div className="form-group">
              <label>Название продукта</label>

              <input
                className="modern-input"
                value={search}
                onChange={e => setSearch(e.target.value)}
                placeholder="Например: сыр, рис, курица..."
                autoFocus
              />
            </div>

            <div className="ingredient-dropdown-static">
              {search.trim() && filteredIngredients.length === 0 && (
                <div className="dropdown-empty">Не найдено</div>
              )}

              {filteredIngredients.slice(0, 12).map(i => (
                <button
                  key={i.id}
                  className="ingredient-option"
                  onClick={() => addItem(i)}
                >
                  + {i.name}
                </button>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

function FoodTag({ item, onRemove }) {
  return (
    <div className="food-tag">
      <span className="food-name">{item.ingredientName}</span>
      <span className="food-amount">есть</span>
      <button className="delete-btn" onClick={() => onRemove(item.ingredientId)}>
        ✕
      </button>
    </div>
  )
}