import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getFridge, matchRecipes, removeFromFridge } from '../api/fridge'
import { getRecipeDetails } from '../api/recipes'
import { addFavorite, getFavorites } from '../api/favorites'

export default function HomePage() {
  const navigate = useNavigate()

  const [data, setData] = useState({ canCookNow: [], needToBuy: [] })
  const [loading, setLoading] = useState(true)

  const [search, setSearch] = useState('')
  const [country, setCountry] = useState('')
  const [category, setCategory] = useState('')

  const [selectedRecipe, setSelectedRecipe] = useState(null)
  const [detail, setDetail] = useState(null)

  const [favoriteIds, setFavoriteIds] = useState(new Set())
  const [favoriteLoadingIds, setFavoriteLoadingIds] = useState(new Set())

  const [cooking, setCooking] = useState(false)

  useEffect(() => {
    loadRecipes()
    loadFavorites()
  }, [])

  const loadRecipes = async () => {
    setLoading(true)

    try {
      const res = await matchRecipes()
      setData(res.data)
    } finally {
      setLoading(false)
    }
  }

  const loadFavorites = async () => {
    try {
      const res = await getFavorites()

      const ids = new Set(
        (res.data || [])
          .map(f => f.recipeId)
          .filter(Boolean)
      )

      setFavoriteIds(ids)
    } catch {
      setFavoriteIds(new Set())
    }
  }

  const allRecipes = useMemo(() => {
    const ready = (data.canCookNow || []).map(r => ({
      ...r,
      isReady: true,
      missingIngredients: r.missingIngredients || []
    }))

    const notReady = (data.needToBuy || []).map(r => ({
      ...r,
      isReady: false,
      missingIngredients: r.missingIngredients || []
    }))

    return [...ready, ...notReady]
  }, [data])

  const countries = useMemo(() => {
    return [...new Set(allRecipes.map(r => r.country).filter(Boolean))]
  }, [allRecipes])

  const categories = useMemo(() => {
    return [...new Set(allRecipes.map(r => r.category).filter(Boolean))]
  }, [allRecipes])

  const filteredRecipes = allRecipes
    .filter(r => (r.title || '').toLowerCase().includes(search.toLowerCase()))
    .filter(r => !country || r.country === country)
    .filter(r => !category || r.category === category)

  const ready = filteredRecipes.filter(r => r.isReady)
  const notReady = filteredRecipes.filter(r => !r.isReady)

  const openRecipe = async (recipe) => {
    setSelectedRecipe(recipe)
    setDetail(null)

    try {
      const res = await getRecipeDetails(recipe.title)
      setDetail(res.data)
    } catch {
      setDetail(null)
    }
  }

  const closeRecipe = () => {
    setSelectedRecipe(null)
    setDetail(null)
    setCooking(false)
  }

  const handleFavorite = async (e, recipeId) => {
    e.stopPropagation()

    if (favoriteIds.has(recipeId) || favoriteLoadingIds.has(recipeId)) {
      return
    }

    setFavoriteLoadingIds(prev => {
      const next = new Set(prev)
      next.add(recipeId)
      return next
    })

    try {
      await addFavorite(recipeId)

      setFavoriteIds(prev => {
        const next = new Set(prev)
        next.add(recipeId)
        return next
      })
    } catch (err) {
      if (err.response?.status === 400 || err.response?.status === 409) {
        setFavoriteIds(prev => {
          const next = new Set(prev)
          next.add(recipeId)
          return next
        })
      } else {
        console.error(err)
        alert('Не удалось добавить рецепт в избранное')
      }
    } finally {
      setFavoriteLoadingIds(prev => {
        const next = new Set(prev)
        next.delete(recipeId)
        return next
      })
    }
  }

const handleCook = async () => {
  if (!selectedRecipe || !detail) return

  setCooking(true)

  try {
    const fridgeRes = await getFridge()
    const fridgeItems = fridgeRes.data || []
    const recipeIngredients = detail.ingredients || []

    const ingredientNamesToRemove = recipeIngredients
      .map(i => i.name || i.ingredientName)
      .filter(Boolean)
      .map(name => name.toLowerCase())

    const fridgeItemsToRemove = fridgeItems.filter(item =>
      ingredientNamesToRemove.includes(
        (item.ingredientName || item.name || '').toLowerCase()
      )
    )

    for (const item of fridgeItemsToRemove) {
      await removeFromFridge(item.ingredientId)
    }

    alert('Готово! Продукты списаны из холодильника.')

    closeRecipe()
    await loadRecipes()
  } catch (err) {
    console.error(err)
    alert('Не удалось списать продукты из холодильника')
  } finally {
    setCooking(false)
  }
}

  if (loading) {
    return <div className="recipes-loading">Подбираем рецепты...</div>
  }

  return (
    <div className="app-container">
      <aside className="sidebar">
        <div className="logo">🍎 FridgeFood</div>

        <div className="filters">
          <h3>ФИЛЬТРЫ</h3>

          <div className="search-wrapper">
            <span className="search-icon">🔍</span>

            <input
              placeholder="Введите название блюда..."
              value={search}
              onChange={e => setSearch(e.target.value)}
              className="search-input"
            />
          </div>

          <FilterGroup
            title="Страна"
            items={countries}
            val={country}
            set={setCountry}
          />

          <FilterGroup
            title="Категория"
            items={categories}
            val={category}
            set={setCategory}
          />
        </div>
      </aside>

      <main className="main-content">
        <header className="main-header">
          <h1>Что приготовить?</h1>

          <div className="header-actions">
            <button className="nav-btn modern-btn" onClick={() => navigate('/fridge')}>
              Мой холодильник 🧊
            </button>

            <button className="nav-btn modern-btn" onClick={() => navigate('/favorites')}>
              Избранное ♥
            </button>
          </div>
        </header>

        <section>
          <h2>Можно приготовить уже сейчас</h2>

          {ready.length === 0 ? (
            <p className="empty-msg">Нет подходящих рецептов. Добавьте продукты в холодильник.</p>
          ) : (
            <div className="recipe-grid">
              {ready.map(r => (
                <RecipeCard
                  key={r.id}
                  recipe={r}
                  onOpen={openRecipe}
                  onFavorite={handleFavorite}
                  isFavorite={favoriteIds.has(r.id)}
                  isFavoriteLoading={favoriteLoadingIds.has(r.id)}
                />
              ))}
            </div>
          )}
        </section>

        <section style={{ marginTop: '40px' }}>
          <h2>Необходимо докупить продукты</h2>

          {notReady.length === 0 ? (
            <p className="empty-msg">Нет рецептов для докупки.</p>
          ) : (
            <div className="recipe-grid">
              {notReady.map(r => (
                <RecipeCard
                  key={r.id}
                  recipe={r}
                  onOpen={openRecipe}
                  onFavorite={handleFavorite}
                  isFavorite={favoriteIds.has(r.id)}
                  isFavoriteLoading={favoriteLoadingIds.has(r.id)}
                />
              ))}
            </div>
          )}
        </section>
      </main>

      {selectedRecipe && (
        <RecipeModal
          recipe={selectedRecipe}
          detail={detail}
          cooking={cooking}
          onClose={closeRecipe}
          onOrder={() => navigate('/store')}
          onCook={handleCook}
        />
      )}
    </div>
  )
}

function FilterGroup({ title, items, val, set }) {
  if (!items.length) return null

  return (
    <div className="filter-group">
      <h4>{title}</h4>

      <div className="chip-container">
        {items.map(i => (
          <button
            key={i}
            className={`chip ${val === i ? 'active' : ''}`}
            onClick={() => set(val === i ? '' : i)}
          >
            {val === i && <span className="check">✓</span>} {i}
          </button>
        ))}
      </div>
    </div>
  )
}

function RecipeCard({ recipe, onOpen, onFavorite, isFavorite, isFavoriteLoading }) {
  return (
    <div className="recipe-card" onClick={() => onOpen(recipe)}>
      <button
        type="button"
        className={`favorite-btn ${isFavorite ? 'active' : ''}`}
        disabled={isFavorite || isFavoriteLoading}
        onClick={e => onFavorite(e, recipe.id)}
        title={isFavorite ? 'Уже в избранном' : 'Добавить в избранное'}
      >
        {isFavoriteLoading ? '…' : '♥'}
      </button>

      <RecipeImage src={recipe.imageUrl} alt={recipe.title} className="recipe-img" />

      <div className="recipe-info">
        <h4>{recipe.title}</h4>

        <p className="meta">
          {recipe.country && <span>{recipe.country}</span>}
          {recipe.category && <span> • {recipe.category}</span>}
          {recipe.matchPercent !== undefined && recipe.matchPercent < 100 && (
            <span> • {recipe.matchPercent}%</span>
          )}
        </p>

        {!recipe.isReady ? (
          <span className="status-badge miss">
            🛒 Докупить: {recipe.missingIngredients?.length || 0}
          </span>
        ) : (
          <span className="status-badge ready">✅ Все продукты есть</span>
        )}
      </div>
    </div>
  )
}

function RecipeImage({ src, alt, className }) {
  const [error, setError] = useState(false)

  if (!src || error) {
    return (
      <div className={`${className} recipe-placeholder`}>
        🍽️
      </div>
    )
  }

  return (
    <img
      src={src}
      alt={alt}
      className={className}
      onError={() => setError(true)}
    />
  )
}

function RecipeModal({ recipe, detail, cooking, onClose, onOrder, onCook }) {
  const ingredients = detail?.ingredients || []
  const instructions = detail?.instructions || ''
  const missing = recipe.missingIngredients || []

  const canCook = recipe.isReady && missing.length === 0

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={e => e.stopPropagation()}>
        <button className="close-btn" onClick={onClose}>✕</button>

        <div className="modal-grid">
          <RecipeImage
            src={detail?.imageUrl || recipe.imageUrl}
            alt={recipe.title}
            className="modal-img"
          />

          <div className="modal-text" style={{ overflowY: 'auto', maxHeight: '85vh' }}>
            <h2>{recipe.title}</h2>

            <div className="recipe-meta-badges">
              {recipe.country && <span className="badge">{recipe.country}</span>}
              {recipe.category && <span className="badge">{recipe.category}</span>}
              {recipe.matchPercent !== undefined && (
                <span className="badge">Совпадение: {recipe.matchPercent}%</span>
              )}
            </div>

            {ingredients.length > 0 && (
              <>
                <h3 style={{ marginTop: '20px' }}>Ингредиенты:</h3>

                <ul className="ing-list-modern">
                  {ingredients.map((i, index) => {
                    const name = i.name || i.ingredientName
                    const isMiss = missing.includes(name)

                    return (
                      <li key={`${name}-${index}`} className={isMiss ? 'miss' : 'have'}>
                        <span>{name}</span>
                        <span className="amount">{i.quantity || ''}</span>
                      </li>
                    )
                  })}
                </ul>
              </>
            )}

            {instructions && (
              <div
                className="instructions-block"
                style={{
                  marginTop: '20px',
                  background: '#f8fafc',
                  padding: '20px',
                  borderRadius: '12px'
                }}
              >
                <h3 style={{ marginTop: 0 }}>Как готовить:</h3>

                <ol style={{ paddingLeft: '20px', margin: 0, lineHeight: '1.6', color: '#334155' }}>
                  {instructions
                    .split(/\\n|\n/)
                    .filter(s => s.trim())
                    .map((step, index) => (
                      <li key={index} style={{ marginBottom: '10px' }}>
                        {step.trim()}
                      </li>
                    ))}
                </ol>
              </div>
            )}

            <div className="action-footer">
              {canCook ? (
                <button
                  className="btn-primary success"
                  onClick={onCook}
                  disabled={cooking || !detail}
                >
                  {cooking ? 'Готовим...' : '🔪 Приготовить'}
                </button>
              ) : (
                <button className="btn-primary warning" onClick={onOrder}>
                  🛒 Перейти в доставку ({missing.length} поз.)
                </button>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}