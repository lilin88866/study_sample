class Event < ActiveRecord::Base
  validates_presence_of :name

  attr_accessible :capacity, :description, :is_public, :name
end
