export const BASE_ITEMS = [
  { id: 'i1', name: 'Куриное филе', basePrice: 350, step: 1000, unit: 'г', image: 'https://images.unsplash.com/photo-1604503468506-a8da13d82791?auto=format&fit=crop&w=400&q=80' },
  { id: 'i3', name: 'Помидоры', basePrice: 45, step: 1, unit: 'шт', image: 'https://images.unsplash.com/photo-1592924357228-91a4daadcfea?auto=format&fit=crop&w=400&q=80' },
  { id: 'i4', name: 'Макароны', basePrice: 85, step: 400, unit: 'г', image: 'https://images.unsplash.com/photo-1551462147-ff29053bfc14?auto=format&fit=crop&w=400&q=80' },
  { id: 'i8', name: 'Хлеб', basePrice: 55, step: 1, unit: 'шт', image: 'https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=400&q=80' },
  { id: 'i9', name: 'Картофель', basePrice: 60, step: 1000, unit: 'г', image: 'https://images.unsplash.com/photo-1518977676601-b53f82aba655?auto=format&fit=crop&w=400&q=80' },
  { id: 'i10', name: 'Лук репчатый', basePrice: 15, step: 1, unit: 'шт', image: 'https://images.unsplash.com/photo-1618512496248-a07fe83aa8cb?auto=format&fit=crop&w=400&q=80' },
  { id: 'i11', name: 'Морковь', basePrice: 20, step: 1, unit: 'шт', image: 'https://images.unsplash.com/photo-1598170845058-32b9d6a5da37?auto=format&fit=crop&w=400&q=80' },
  { id: 'i13', name: 'Рис', basePrice: 110, step: 800, unit: 'г', image: 'https://images.unsplash.com/photo-1586201375761-83865001e31c?auto=format&fit=crop&w=400&q=80' },
  { id: 'i17', name: 'Базилик', basePrice: 90, step: 50, unit: 'г', image: 'https://images.unsplash.com/photo-1615485925600-97237c4fc1ec?auto=format&fit=crop&w=400&q=80' },
  { id: 'i18', name: 'Огурцы', basePrice: 35, step: 1, unit: 'шт', image: 'https://images.unsplash.com/photo-1604977042946-1eecc30f269e?auto=format&fit=crop&w=400&q=80' },
  { id: 'i19', name: 'Болгарский перец', basePrice: 65, step: 1, unit: 'шт', image: 'https://images.unsplash.com/photo-1563565375-f3fdfdbefa83?auto=format&fit=crop&w=400&q=80' },
  { id: 'i21', name: 'Сливочное масло', basePrice: 180, step: 180, unit: 'г', image: 'https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?auto=format&fit=crop&w=400&q=80' },
  { id: 'i23', name: 'Растительное масло', basePrice: 120, step: 1000, unit: 'мл', image: 'https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?auto=format&fit=crop&w=400&q=80' },
  { id: 'i7', name: 'Молоко', basePrice: 89, step: 1000, unit: 'мл', image: 'https://images.unsplash.com/photo-1563636619-e9143da7973b?auto=format&fit=crop&w=400&q=80' },
  { id: 'i6', name: 'Сыр Гауда', basePrice: 220, step: 200, unit: 'г', image: 'https://images.unsplash.com/photo-1631379578550-7038263db699?auto=format&fit=crop&w=400&q=80' },
  { id: 'i16', name: 'Свинина', basePrice: 450, step: 1000, unit: 'г', image: 'https://images.unsplash.com/photo-1628268909376-e8c44bb3153f?auto=format&fit=crop&w=400&q=80' },
  { id: 'i30', name: 'Лосось (филе)', basePrice: 950, step: 500, unit: 'г', image: 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?auto=format&fit=crop&w=400&q=80' },
  { id: 'i37', name: 'Авокадо', basePrice: 120, step: 1, unit: 'шт', image: 'https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?auto=format&fit=crop&w=400&q=80' },
  { id: 'i39', name: 'Клубника', basePrice: 350, step: 500, unit: 'г', image: 'https://images.unsplash.com/photo-1464965911861-746a04b4bca6?auto=format&fit=crop&w=400&q=80' },
  { id: 'i40', name: 'Шпинат', basePrice: 100, step: 100, unit: 'г', image: 'https://images.unsplash.com/photo-1576045057995-568f588f82fb?auto=format&fit=crop&w=400&q=80' }
]

export const SHOPS = [
  { id: 'magnit', name: 'Магнит', color: '#E1001A', priceMult: 0.92, assortProb: 0.8 },
  { id: 'pyaterochka', name: 'Пятерочка', color: '#E32636', priceMult: 0.98, assortProb: 0.9 },
  { id: 'lenta', name: 'Лента', color: '#002882', priceMult: 1.05, assortProb: 1.0 },
  { id: 'perekrestok', name: 'Перекресток', color: '#006400', priceMult: 1.15, assortProb: 0.85 }
]

export const STORE_INVENTORY = []

SHOPS.forEach(shop => {
  BASE_ITEMS.forEach((item, index) => {
    const pseudoRandom = (index * shop.priceMult) % 1

    if (pseudoRandom < shop.assortProb || shop.id === 'lenta') {
      const exactPrice = item.basePrice * shop.priceMult
      const finalPrice = Math.floor(exactPrice) + (index % 2 === 0 ? 0.90 : 0.50)

      STORE_INVENTORY.push({
        ...item,
        shopId: shop.id,
        shopName: shop.name,
        price: Number(finalPrice.toFixed(2))
      })
    }
  })
})