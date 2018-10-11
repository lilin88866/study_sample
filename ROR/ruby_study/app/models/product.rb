class Product < ActiveRecord::Base
  attr_accessible :description, :image_url, :title, :price
  validates_presence_of:title
  validate:price_must_be_grater_than_zero
  validates_format_of:image_url,
                     :with => %r{http://}i,
                     :message =>"must start with http"
  has_many :line_item
  protected
  def price_must_be_grater_than_zero
    errors.add(:price,"price_must_be_grater_than_zero") if price.nil? || price <= 0
  end
  def self.find_products_for_sale
    find(:all,:order => "title")
  end

end
